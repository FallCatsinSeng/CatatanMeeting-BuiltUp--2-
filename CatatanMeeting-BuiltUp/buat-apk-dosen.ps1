$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
if (Test-Path '.gradle\jdk17\bin\java.exe') { $env:JAVA_HOME = Join-Path $PSScriptRoot '.gradle\jdk17' }
if (!$env:ANDROID_HOME) { $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk" }
Write-Host 'Catatan Meeting - APK dosen menggunakan OPENROUTER_API_KEY dari .env'
Write-Host 'Kunci dapat diambil dari APK. Gunakan kunci khusus demo.'
& .\gradlew.bat -PdemoDosen --no-build-cache --no-configuration-cache :app:assembleDebug :app:testDebugUnitTest
if ($LASTEXITCODE -ne 0) { throw 'Build gagal. Periksa konfigurasi .env dan pesan Gradle di atas.' }
$apk = Join-Path $PSScriptRoot 'CatatanMeeting-Dosen.apk'
Copy-Item -LiteralPath 'app\build\dosen\outputs\apk\debug\app-debug.apk' -Destination $apk -Force
Write-Host "Berhasil. APK siap dipasang di HP dosen: $apk" -ForegroundColor Green
