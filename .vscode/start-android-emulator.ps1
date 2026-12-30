$ErrorActionPreference = "Continue"

$androidSdk = Join-Path $env:LOCALAPPDATA "Android\Sdk"
$adb = Join-Path $androidSdk "platform-tools\adb.exe"
$emulator = Join-Path $androidSdk "emulator\emulator.exe"
$serial = "emulator-5554"

$devices = & $adb devices 2>$null
$isOnline = $devices | Where-Object { $_ -match "^$serial\s+device$" }
if (-not $isOnline) {
    Start-Process $emulator -ArgumentList @(
        "-avd", "Android_Tester",
        "-port", "5554",
        "-no-snapshot-save",
        "-no-boot-anim"
    ) -WindowStyle Normal
    & $adb -s $serial wait-for-device
}

$deadline = (Get-Date).AddMinutes(5)
do {
    $bootCompleted = (& $adb -s $serial shell getprop sys.boot_completed 2>$null).Trim()
    if ($bootCompleted -ne "1") {
        Start-Sleep -Seconds 2
    }
} while ($bootCompleted -ne "1" -and (Get-Date) -lt $deadline)

if ($bootCompleted -ne "1") {
    throw "Android Tester did not finish booting."
}

Write-Host "Android Tester is ready."
