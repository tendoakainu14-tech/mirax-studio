$env:JAVA_HOME = "D:\AndroidDev\jdk\jdk-17.0.21.1+2"
$env:ANDROID_HOME = "D:\AndroidDev\sdk"
$env:ANDROID_SDK_ROOT = "D:\AndroidDev\sdk"
$env:GRADLE_USER_HOME = "D:\AndroidDev\gradle-home"
$gradle = "D:\AndroidDev\gradle-dist\gradle-8.10.2\bin\gradle.bat"

Push-Location $PSScriptRoot
& $gradle assembleRelease bundleRelease --no-daemon
Pop-Location
