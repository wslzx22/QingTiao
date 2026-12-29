# Offline regression suite. Use a dedicated test emulator, with both apps installed,
# QingTiao accessibility enabled and the fixture explicitly selected.
[CmdletBinding()]
param(
    [Parameter(Mandatory=$true)][string]$Serial,
    [string]$Adb = 'adb',
    [ValidateSet('OFF','AFTER','EARLY')][string]$Mode = 'OFF',
    [switch]$OnlyReward,
    [switch]$OnlyNew,
    [switch]$ExtrasOff
)
$ErrorActionPreference = 'Stop'
function Invoke-FixtureCommand {
    & $Adb -s $Serial @args
    if ($LASTEXITCODE -ne 0) { throw "adb command failed for $Serial" }
}
$cases = [ordered]@{
    splash=$true; shake=$true; popup=$true; skipid=$true; parent=$true; late=$true
    negative=$false; distract=$false; blocked=$false; password=$false
    wrongdesc=$false; trap=$false; check=$false
    interstitial=$true; video=$true; endcard=$true; ordinary=$false
    novideo=$false; normalclose=$false
}
if ($OnlyNew -and $OnlyReward) {throw 'Choose only one subset.'}
if ($OnlyReward -or $OnlyNew) { $cases = [ordered]@{} }
if (!$OnlyReward) {
    foreach ($name in @('banner','feed','floatad','promo','member','installad','swipead','englishbanner','collapse','playable')) {
        $cases[$name] = !$ExtrasOff
    }
    $cases.splashbare=$true
    foreach ($name in @('unrelatedx','article','ordinarycoupon','paymentpromo','notad','consent',
                        'sibling','misleading','adinfo','appupdate')) { $cases[$name]=$false }
}
$cases.rewardnamed=$false
$cases.rewardpromo=$false
$early = $Mode -eq 'EARLY'
$done = $Mode -ne 'OFF'
if (!$OnlyNew) {
$cases.reward = $early
$cases.rewardclose = $early
$cases.rewarddone = $done
$cases.rewardchange = $done
$cases.rewardfade = $early
$cases.rewarddialog = $early
# A stand-alone forfeit prompt is never enough. Only follow a recent automatic close.
$cases.rewardexit = $false
$cases.rewardwatch = $false
$cases.rewardclaim = $false
$cases.rewardwait = $false
}
Write-Output "Reward mode $Mode, added categories disabled = $ExtrasOff"
$failed = 0
foreach ($case in $cases.Keys) {
    $start = Invoke-FixtureCommand shell am start -W -S -n net.qingtiao.fixture/.MainActivity --es mode $case
    if (($start -join ' ') -notmatch 'Status: ok') { throw "Could not start test case $case" }
    $pidNow = (Invoke-FixtureCommand shell pidof net.qingtiao.fixture).Trim()
    if ($pidNow -notmatch '^[0-9]+$') { throw 'No unique fixture process id' }
    if ($case -in @('rewardchange','rewarddialog')) { Start-Sleep -Milliseconds 3200 }
    elseif ($case -in @('late','rewardfade')) { Start-Sleep -Milliseconds 2200 }
    else { Start-Sleep -Milliseconds 1050 }
    $lines = @(Invoke-FixtureCommand shell logcat -d "--pid=$pidNow" -s QingFixture:I)
    $ready = @($lines | Where-Object { $_ -match "ready:$case\s*$" }).Count
    $hits = @($lines | Where-Object { $_ -match "clicked:$case\s*$" }).Count
    $expected = [int]$cases[$case]
    $valid = -not ($lines -match 'wrong:')
    if ($case -eq 'rewardchange') {
        $before = [bool]($lines -match 'early:rewardchange')
        $after = [bool]($lines -match 'earned:rewardchange')
        $valid = $valid -and ($before -eq $early) -and ($after -ne $early)
    }
    if ($case -eq 'rewarddialog') {
        $entered = [bool]($lines -match 'confirm:rewarddialog')
        $valid = $valid -and ($entered -eq $early)
    }
    if ($ready -eq 1 -and $hits -eq $expected -and $valid) { $result='PASS' }
    else { $result='FAIL'; $failed++ }
    Write-Output "$result  $case  expected=$expected actual=$hits ready=$ready sequence=$valid"
    if ($result -eq 'FAIL') { Write-Output $lines }
}
if ($failed -gt 0) { throw "$failed of $($cases.Count) checks failed" }
Write-Output "All $($cases.Count) fixture cases passed."
