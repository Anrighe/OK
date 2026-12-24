# Build OK on Linux

Requirements: JDK 21, Android SDK (platform 35, build-tools 35.0.0), Gradle 8.11.1 on PATH.

The SDK is expected in `~/Android/Sdk`; set `ANDROID_HOME` if it is elsewhere.

```bash
./build.sh
```

APK: `output/OK-debug.apk`

To update an app installed from another machine or from a GitHub release, copy the same `debug.keystore` to `~/.android/` first.