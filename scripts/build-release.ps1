param(
    [switch]$InitKeystore
)

$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $RepoRoot

try {
    # Use Android Studio's bundled JBR (JDK 21) if system JAVA_HOME is older than 17
    $jbr = @(
        "C:\Program Files\Android\Android Studio\jbr",
        "$env:LOCALAPPDATA\Programs\Android Studio\jbr"
    ) | Where-Object { Test-Path $_ } | Select-Object -First 1

    if ($jbr) {
        $env:JAVA_HOME = $jbr
        $env:PATH = "$jbr\bin;$env:PATH"
    }

    if ($InitKeystore) {
        $keystorePath = Join-Path $RepoRoot "release.keystore"
        if (Test-Path $keystorePath) {
            Write-Host "release.keystore already exists at $keystorePath" -ForegroundColor Yellow
            exit 0
        }
        Write-Host "Generating upload keystore (release.keystore)..." -ForegroundColor Cyan
        & keytool -genkeypair -v -keystore $keystorePath -keyalg RSA -keysize 2048 -validity 10000 -alias ampwgen
        Write-Host "`nNow create keystore.properties (gitignored) with:" -ForegroundColor Green
        Write-Host "storeFile=release.keystore"
        Write-Host "storePassword=<your-store-password>"
        Write-Host "keyAlias=ampwgen"
        Write-Host "keyPassword=<your-key-password>"
        exit 0
    }

    if (-not (Test-Path (Join-Path $RepoRoot "keystore.properties"))) {
        throw "Missing keystore.properties. Run '.\scripts\build-release.ps1 -InitKeystore' first to set up release signing."
    }

    # Read versionName from app/build.gradle.kts
    $buildGradle = Get-Content (Join-Path $RepoRoot "app\build.gradle.kts") -Raw
    if ($buildGradle -match 'versionName\s*=\s*"([^"]+)"') {
        $version = $Matches[1]
    } else {
        throw "Could not parse versionName from app/build.gradle.kts"
    }

    Write-Host "Running unit tests..." -ForegroundColor Cyan
    & .\gradlew.bat testDebugUnitTest
    if ($LASTEXITCODE -ne 0) { throw "Unit tests failed" }

    Write-Host "Building signed release AAB and APK for v$version..." -ForegroundColor Cyan
    & .\gradlew.bat bundleRelease assembleRelease
    if ($LASTEXITCODE -ne 0) { throw "Release build failed" }

    $releasesDir = Resolve-Path (Join-Path $RepoRoot "..\ampwgen-releases")
    $appBuildDir = Join-Path $env:TEMP "ampwgen-android-build\app"
    $aabSrc = Join-Path $appBuildDir "outputs\bundle\release\app-release.aab"
    $apkSrc = Join-Path $appBuildDir "outputs\apk\release\app-release.apk"

    $aabDst = Join-Path $releasesDir "ampwgen-android-$version.aab"
    $apkDst = Join-Path $releasesDir "ampwgen-android-$version.apk"

    Copy-Item $aabSrc $aabDst -Force
    Copy-Item $apkSrc $apkDst -Force

    Write-Host "`nRelease artifacts ready:" -ForegroundColor Green
    Write-Host "  AAB (Google Play): $aabDst"
    Write-Host "  APK (Sideload):    $apkDst"
} finally {
    Pop-Location
}
