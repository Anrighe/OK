@echo off
setlocal
set "ANDROID_HOME=C:\Android"
set "ANDROID_SDK_ROOT=C:\Android"

where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradel was not found.
  echo Install Grade 8.11.1 and add the bin directory to PATH environment variable.
  echo Download: https://services.gradle.org/distributions/gradle-8.11.1-bin.zip
  pause
  exit /b 1
)

echo Building OK...
gradle --no-daemon assembleDebug
if errorlevel 1 (
  echo.
  echo Build failed. Check the errors above.
  pause
  exit /b 1
)

if not exist output mkdir output
copy /Y "app\build\outputs\apk\debug\app-debug.apk" "output\OK-debug.apk" >nul
if errorlevel 1 (
  echo APK non found in the Gradle output directory.
  pause
  exit /b 1
)
echo.
echo created APK: %CD%\output\OK-debug.apk
pause
