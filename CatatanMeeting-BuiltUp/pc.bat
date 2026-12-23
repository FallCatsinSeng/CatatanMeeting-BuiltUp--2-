@echo off
setlocal
cd /d "%~dp0"
if exist ".gradle\jdk17\bin\java.exe" set "JAVA_HOME=%CD%\.gradle\jdk17"
if not defined ANDROID_HOME set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "ANDROID_AVD_HOME=%CD%\.avd"
set "ANDROID_SERIAL=emulator-5580"
set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
if not exist "%ANDROID_AVD_HOME%" mkdir "%ANDROID_AVD_HOME%"
if not exist "%ANDROID_AVD_HOME%\CatatanPC.ini" (
  echo Membuat emulator CatatanPC untuk penggunaan pertama...
  echo no| "%JAVA_HOME%\bin\java.exe" "-Dcom.android.sdkmanager.toolsdir=%ANDROID_HOME%\cmdline-tools\latest" -classpath "%ANDROID_HOME%\cmdline-tools\latest\lib\avdmanager-classpath.jar" com.android.sdklib.tool.AvdManagerCli create avd -n CatatanPC -k "system-images;android-36;google_apis_playstore;x86_64" -d pixel_5
  if errorlevel 1 exit /b 1
)
"%ADB%" emu avd name 2>nul | findstr /x /c:"CatatanPC" >nul
if errorlevel 1 (
  "%ADB%" get-state >nul 2>nul
  if not errorlevel 1 goto occupied
  echo Menjalankan emulator. Tunggu sampai Android siap...
  start "" "%ANDROID_HOME%\emulator\emulator.exe" -avd CatatanPC -port 5580 -gpu swiftshader_indirect
)
for /l %%i in (1,1,120) do (
  "%ADB%" shell getprop sys.boot_completed 2>nul | findstr /b "1" >nul
  if not errorlevel 1 goto ready
  ping -n 4 127.0.0.1 >nul
)
echo Emulator belum siap. Cek Android SDK dan virtualisasi.
exit /b 1
:ready
"%ADB%" emu avd name 2>nul | findstr /x /c:"CatatanPC" >nul
if errorlevel 1 goto occupied
call jalankan.bat
exit /b %errorlevel%
:occupied
echo Port 5580 digunakan emulator lain.
exit /b 1
