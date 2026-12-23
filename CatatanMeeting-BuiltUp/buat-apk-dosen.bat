@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0buat-apk-dosen.ps1"
set "hasil=%errorlevel%"
if not "%hasil%"=="0" echo APK baru gagal dibuat. Jangan bagikan file lama.
pause
exit /b %hasil%
