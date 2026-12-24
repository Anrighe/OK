# Build OK on Windows

Requirements: JDK 21, Android SDK command-line tools (platform 35 and build-tools 35.0.0), and Gradle 8.11.1 on PATH.

From PowerShell, open this folder and run:

```powershell
.\build.bat
```

The APK is generated at `app\build\outputs\apk\debug\app-debug.apk` and copied to `output\OK-debug.apk`.
