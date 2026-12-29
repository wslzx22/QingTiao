[CmdletBinding()]
param([string]$JavaHome = $env:JAVA_HOME)
$ErrorActionPreference = 'Stop'
if (-not $JavaHome) {
    throw 'Set JAVA_HOME to JDK 17 or pass -JavaHome.'
}
$dir = "$PSScriptRoot\..\build\unit"
[IO.Directory]::CreateDirectory($dir) | Out-Null
& "$JavaHome\bin\javac.exe" --release 8 -encoding UTF-8 -d $dir "$PSScriptRoot\..\app\src\main\java\net\qingtiao\skip\Rules.java" "$PSScriptRoot\RulesTest.java"
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
& "$JavaHome\bin\java.exe" -cp $dir net.qingtiao.skip.RulesTest
if ($LASTEXITCODE -ne 0) { throw 'Rule test failure' }
