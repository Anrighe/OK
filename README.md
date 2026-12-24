# OK - Odio Klarna

Android loyalty-card wallet built with Kotlin and Jetpack Compose.

## Features
- Italian and English interface, selectable in Settings.
- Light and dark themes.
- Loyalty cards with barcode/QR, photo or emoji.
- Edit existing cards.
- Local persistence using SharedPreferences and app-private files.
- Android Auto Backup for the card data and card images when a backup transport/account is configured on the device.
- Manual wallet export/import as a ZIP archive, including images.

## Build on Windows
Run `build.bat` from this project directory. The APK is copied to `output\OK-debug.apk`.

The application ID remains `it.cardpocket.app` so this version can update the earlier CardPocket/OK installation and retain its local data. The version code has been increased to 2.

## Backup notes
Android Auto Backup is best-effort and depends on the device's backup configuration and available backup transport. The app always continues to save cards locally. For a portable copy independent of Google Backup, use **Settings → Export wallet** and keep the resulting ZIP somewhere outside the app. Use **Import wallet** to restore it; importing replaces the current wallet on the device.
