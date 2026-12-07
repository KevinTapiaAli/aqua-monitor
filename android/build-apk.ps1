param([string]$Output = (Join-Path $PSScriptRoot "Aqua-Monitor-prueba.apk"))

$ErrorActionPreference = "Stop"
$androidSdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { Join-Path $env:LOCALAPPDATA "Android/Sdk" }
$buildTools = Join-Path $androidSdk "build-tools/35.0.1"
$androidJar = Join-Path $androidSdk "platforms/android-36/android.jar"
$buildDir = Join-Path $PSScriptRoot "build"

function Run-AndroidBuildTool {
  param([string]$Command, [string[]]$Arguments)
  & $Command @Arguments
  if ($LASTEXITCODE -ne 0) { throw "Falló $Command (código $LASTEXITCODE)" }
}

New-Item -Path $buildDir, "$buildDir/classes", "$buildDir/dex" -ItemType Directory -Force | Out-Null
$resources = Join-Path $buildDir "resources.zip"
$unsigned = Join-Path $buildDir "unsigned.apk"
$aligned = Join-Path $buildDir "aligned.apk"
$classesJar = Join-Path $buildDir "classes.jar"
$store = Join-Path $buildDir "aqua-debug.jks"

Run-AndroidBuildTool "$buildTools/aapt2.exe" @("compile", "--dir", "$PSScriptRoot/res", "-o", $resources)
Run-AndroidBuildTool "$buildTools/aapt2.exe" @("link", "-I", $androidJar, "--manifest", "$PSScriptRoot/AndroidManifest.xml", "-A", "$PSScriptRoot/assets", "-o", $unsigned, $resources)
Run-AndroidBuildTool "javac.exe" @("-encoding", "UTF-8", "--release", "8", "-cp", $androidJar, "-d", "$buildDir/classes", "$PSScriptRoot/src/MainActivity.java")
Run-AndroidBuildTool "jar.exe" @("cf", $classesJar, "-C", "$buildDir/classes", ".")
Run-AndroidBuildTool "$buildTools/d8.bat" @("--min-api", "26", "--lib", $androidJar, "--output", "$buildDir/dex", $classesJar)
Run-AndroidBuildTool "jar.exe" @("uf", $unsigned, "-C", "$buildDir/dex", "classes.dex")
Run-AndroidBuildTool "$buildTools/zipalign.exe" @("-f", "4", $unsigned, $aligned)

$env:AQUA_APK_KS_PASS = "android"
try {
  if (-not (Test-Path -LiteralPath $store)) {
    Run-AndroidBuildTool "keytool.exe" @("-genkeypair", "-alias", "androiddebugkey", "-keystore", $store,
      "-storepass:env", "AQUA_APK_KS_PASS", "-keypass:env", "AQUA_APK_KS_PASS", "-storetype", "JKS",
      "-keyalg", "RSA", "-keysize", "2048", "-validity", "10000", "-dname", "CN=Aqua Monitor Debug")
  }
  Run-AndroidBuildTool "$buildTools/apksigner.bat" @("sign", "--ks", $store, "--ks-key-alias", "androiddebugkey",
    "--ks-pass", "env:AQUA_APK_KS_PASS", "--key-pass", "env:AQUA_APK_KS_PASS", "--out", $Output, $aligned)
} finally {
  Remove-Item Env:AQUA_APK_KS_PASS -ErrorAction SilentlyContinue
}
Run-AndroidBuildTool "$buildTools/apksigner.bat" @("verify", "--verbose", $Output)
Run-AndroidBuildTool "$buildTools/zipalign.exe" @("-c", "4", $Output)
Get-Item -LiteralPath $Output | Select-Object FullName, Length
