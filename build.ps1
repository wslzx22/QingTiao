# Build a standalone APK with the Android SDK and JDK 17. No network or Gradle needed.
[CmdletBinding()]
param(
    [string]$ProjectRoot = $PSScriptRoot,
    [ValidatePattern('^[a-zA-Z0-9][a-zA-Z0-9_-]{0,63}$')]
    [string]$Name = 'QingTiao',
    [string]$SigningDir = (Join-Path $env:LOCALAPPDATA 'QingTiao\signing')
)
$ErrorActionPreference = 'Stop'

function Invoke-BuildTool {
    param([string]$Program, [string[]]$Arguments)
    & $Program @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "$(Split-Path -Leaf $Program) exited with code $LASTEXITCODE"
    }
}

function Find-Toolchain {
    param([string[]]$Candidates, [string[]]$Required, [string]$Hint)
    foreach ($path in $Candidates) {
        if (-not $path) { continue }
        $missing = $Required | Where-Object { -not (Test-Path -LiteralPath (Join-Path $path $_) -PathType Leaf) }
        if (-not $missing) { return (Resolve-Path -LiteralPath $path).Path }
    }
    throw $Hint
}

$jdk = Find-Toolchain @($env:JAVA_HOME) @('bin\javac.exe', 'bin\jar.exe', 'bin\java.exe', 'bin\keytool.exe') 'Set JAVA_HOME to JDK 17.'
$platforms = @()
$versions = @()
foreach ($sdk in @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT, "$env:LOCALAPPDATA\Android\Sdk")) {
    if (-not $sdk) { continue }
    $platforms += @("$sdk\platforms\android-35", "$sdk\platform\android-35")
    $versions += Get-ChildItem -LiteralPath "$sdk\build-tools" -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -eq 'android-15' -or $_.Name -match '^(3[5-9]|[4-9]\d)\.\d+\.\d+$' } |
        Sort-Object Name -Descending | Select-Object -ExpandProperty FullName
}
$platform = Find-Toolchain $platforms @('android.jar') 'Install Android SDK Platform 35 and set ANDROID_HOME.'
$bt = Find-Toolchain $versions @('aapt2.exe', 'zipalign.exe', 'lib\d8.jar', 'lib\apksigner.jar', 'core-lambda-stubs.jar') 'Install Android SDK Build Tools 35.0.0 and set ANDROID_HOME.'
$android = "$platform\android.jar"
$java = "$jdk\bin\java.exe"
$main = Join-Path (Resolve-Path -LiteralPath $ProjectRoot).Path 'app\src\main'
$out = Join-Path $PSScriptRoot "build\$Name"
$work = Join-Path $out ([Guid]::NewGuid().ToString('N'))
$apk = "$out\$Name.apk"
$signing = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($SigningDir)
$keystore = "$signing\qingtiao.p12"
$pass = "$signing\password.txt"
if ((Test-Path -LiteralPath $keystore) -ne (Test-Path -LiteralPath $pass)) {
    throw 'Incomplete signing directory. Restore both qingtiao.p12 and password.txt from your backup.'
}
foreach ($dir in @("$work\gen", "$work\classes", "$work\dex", $signing)) {
    [System.IO.Directory]::CreateDirectory($dir) | Out-Null
}

Invoke-BuildTool "$bt\aapt2.exe" @('compile', '--dir', "$main\res", '-o', "$work\res.zip")
$link = @('link', '-I', $android, '--manifest', "$main\AndroidManifest.xml",
    '--min-sdk-version', '26', '--target-sdk-version', '35',
    '--java', "$work\gen", '-o', "$work\base.apk")
if (Test-Path -LiteralPath "$main\assets" -PathType Container) { $link += @('-A', "$main\assets") }
Invoke-BuildTool "$bt\aapt2.exe" ($link + "$work\res.zip")
$sources = Get-ChildItem -LiteralPath "$main\java", "$work\gen" -File -Filter '*.java' -Recurse |
    Sort-Object FullName | Select-Object -ExpandProperty FullName
Invoke-BuildTool "$jdk\bin\javac.exe" (@('-encoding', 'UTF-8', '-source', '8', '-target', '8',
    '-bootclasspath', "$android;$bt\core-lambda-stubs.jar", '-d', "$work\classes") + $sources)
Invoke-BuildTool "$jdk\bin\jar.exe" @("-J-Djava.io.tmpdir=$work", 'cf', "$work\classes.jar", '-C', "$work\classes", '.')
Invoke-BuildTool $java @('-cp', "$bt\lib\d8.jar", 'com.android.tools.r8.D8', '--release',
    '--lib', $android, '--min-api', '26', '--output', "$work\dex", "$work\classes.jar")
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [System.IO.Compression.ZipFile]::Open("$work\base.apk", 'Update')
try {
    foreach ($dex in Get-ChildItem -LiteralPath "$work\dex" -File -Filter 'classes*.dex') {
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $dex.FullName, $dex.Name) | Out-Null
    }
} finally {
    $archive.Dispose()
}
Invoke-BuildTool "$bt\zipalign.exe" @('-p', '4', "$work\base.apk", "$work\aligned.apk")

# Keep the key and its local password outside the project. Back up both privately.
if (-not (Test-Path -LiteralPath $keystore)) {
    if (-not (Test-Path -LiteralPath $pass)) {
        $random = New-Object byte[] 32
        $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
        try { $rng.GetBytes($random) } finally { $rng.Dispose() }
        $secret = [Text.Encoding]::ASCII.GetBytes([Convert]::ToBase64String($random))
        $stream = [IO.File]::Open($pass, 'CreateNew', 'Write', 'None')
        try { $stream.Write($secret, 0, $secret.Length) } finally { $stream.Dispose() }
    }
    Invoke-BuildTool "$jdk\bin\keytool.exe" @('-genkeypair', '-keystore', $keystore,
        '-storetype', 'PKCS12', '-storepass:file', $pass, '-keypass:file', $pass,
        '-alias', 'qingtiao', '-keyalg', 'RSA', '-keysize', '3072', '-validity', '11000',
        '-dname', 'CN=QingTiao, OU=Android, O=QingTiao', '-noprompt')
}
$signer = @('-jar', "$bt\lib\apksigner.jar")
Invoke-BuildTool $java ($signer + @('sign', '--ks', $keystore, '--ks-key-alias', 'qingtiao',
    '--ks-pass', "file:$pass", '--v4-signing-enabled', 'false',
    '--out', "$work\signed.apk", "$work\aligned.apk"))
Invoke-BuildTool $java ($signer + @('verify', '--verbose', '--print-certs', "$work\signed.apk"))
Invoke-BuildTool "$bt\zipalign.exe" @('-c', '-p', '4', "$work\signed.apk")
Copy-Item -LiteralPath "$work\signed.apk" -Destination $apk
Write-Host "APK     $apk"
Write-Host "SHA256  $((Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash)"

# The only directory removed is this build's unique scratch directory.
$scratch = (Resolve-Path -LiteralPath $work).Path
if ((Split-Path -Parent $scratch) -eq (Resolve-Path -LiteralPath $out).Path -and
    (Split-Path -Leaf $scratch) -match '^[0-9a-f]{32}$') {
    Remove-Item -LiteralPath $scratch -Recurse -Force
}
