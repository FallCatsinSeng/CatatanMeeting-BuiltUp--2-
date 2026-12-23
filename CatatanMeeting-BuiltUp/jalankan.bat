@echo off
setlocal
cd /d "%~dp0"
if exist "local.properties" for /f "tokens=1,* delims==" %%A in (local.properties) do if "%%A"=="terminal.jdk" set "JAVA_HOME=%%B"
if exist ".gradle\jdk17\bin\java.exe" set "JAVA_HOME=%CD%\.gradle\jdk17"
if not defined ANDROID_HOME set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
call gradlew.bat assembleDebug testDebugUnitTest
if errorlevel 1 exit /b 1
echo APK tersedia di app\build\outputs\apk\debug\app-debug.apk
if /i "%~1"=="build" exit /b 0
if not exist "%ADB%" (
  echo Periksa ANDROID_HOME dan instal Android SDK Platform-Tools.
  exit /b 1
)
"%ADB%" get-state >nul
if errorlevel 1 (
  echo Hubungkan satu HP dengan USB debugging aktif atau jalankan satu emulator.
  exit /b 1
)
"%ADB%" install -r "app\build\outputs\apk\debug\app-debug.apk"
if errorlevel 1 exit /b 1
"%ADB%" shell am start -n com.example.catatanmeeting/.SplashActivity
exit /b %errorlevel%
