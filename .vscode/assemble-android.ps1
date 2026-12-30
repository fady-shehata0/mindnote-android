$ErrorActionPreference = "Stop"
$jdkHome = "C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot"

if (-not (Test-Path (Join-Path $jdkHome "bin\java.exe"))) {
    throw "JDK 21 was not found at $jdkHome."
}

$env:JAVA_HOME = $jdkHome
$env:Path = "$(Join-Path $jdkHome 'bin');$env:Path"
& (Join-Path $PSScriptRoot "..\gradlew.bat") assembleDebug
exit $LASTEXITCODE
