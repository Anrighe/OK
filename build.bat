@echo off
setlocal
set "ANDROID_HOME=C:\Android"
set "ANDROID_SDK_ROOT=C:\Android"

where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle non trovato.
  echo Installa Gradle 8.11.1 e aggiungi la cartella bin al PATH.
  echo Download: https://services.gradle.org/distributions/gradle-8.11.1-bin.zip
  pause
  exit /b 1
)

echo Building OK...
gradle --no-daemon assembleDebug
if errorlevel 1 (
  echo.
  echo Build fallita. Controlla gli errori mostrati sopra.
  pause
  exit /b 1
)

if not exist output mkdir output
copy /Y "app\build\outputs\apk\debug\app-debug.apk" "output\OK-debug.apk" >nul
if errorlevel 1 (
  echo APK non trovato nella cartella di output di Gradle.
  pause
  exit /b 1
)
echo.
echo APK creato: %CD%\output\OK-debug.apk
pause
