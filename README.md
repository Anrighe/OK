# OK - Odio Klarna

<p align="center">
  <strong>A simple, privacy-focused Android wallet for loyalty cards and QR codes.</strong>
</p>

<p align="center">
  <img src="https://github.com/user-attachments/assets/6ef2b7d3-47a5-4c63-aa61-e19bcdac3ae4" width="32%" alt="Home screen">
  &nbsp;&nbsp;
  <img src="https://github.com/user-attachments/assets/58d28273-c5a8-441d-ab8a-d7d36e51ff39" width="32%" alt="Loyalty card screen">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Material%203-6750A4?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Material 3">
</p>

## Features
- Barcode/QR cards with photo or emoji; add and edit
- Scan with the camera or from an image
- Full-screen code view with max brightness and screen kept on
- Most used cards listed first
- Home screen shortcuts to cards
- Favorites, notes and colors per card
- Delete confirmation and duplicate code warning
- Rotate barcodes
- Optional app lock (fingerprint or screen lock), off by default
- Italian and English; system, light and dark themes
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
When uninstalling on Android 10+, tick **keep app data** to get your cards back automatically on reinstall.
 
Auto Backup needs Google backup enabled on the phone. It runs periodically, is limited to 25 MB and is not guaranteed. Photos are compressed on Android 9+.
 
For a safe copy, use **Settings → Export wallet**. **Import wallet** replaces the current cards.