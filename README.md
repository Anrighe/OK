# OK - Odio Klarna

A simple Android wallet for loyalty cards and QR codes (Kotlin, Jetpack Compose).

## Features
- Barcode/QR cards with photo or emoji; add and edit
- Scan with the camera or from an image
- Full-screen code view with max brightness and screen kept on
- Most used cards listed first
- Home screen shortcuts to cards
- Italian and English; light and dark themes
- Cards stored locally on the device
- Android Auto Backup to Google
- Wallet export/import as ZIP, including images

## Build (Windows)
Requirements: Android 8.0+ device; JDK 21, Android SDK (platform 35, build-tools 35.0.0) in `C:\Android`, Gradle 8.11.1 on PATH.

```powershell
.\build.bat
```

APK: `output\OK-debug.apk`

Keep the same signing key (`%USERPROFILE%\.android\debug.keystore`), otherwise a new build can't update the installed app or restore its backup.

## Release
Publish a GitHub release with a tag such as `v1.2.0-beta`; the APK is built and attached to it. Requires the `DEBUG_KEYSTORE_BASE64` repository secret (`debug.keystore` in Base64).

## Backup
Auto Backup needs Google backup enabled on the phone. It runs periodically, is limited to 25 MB and is not guaranteed. Photos are compressed on Android 9+.

For a safe copy, use **Settings → Export wallet**. **Import wallet** replaces the current cards.