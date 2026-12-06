# NOVA RGB — Android app for ESP32-S3

A bilingual Persian/English Android controller for a single addressable RGB LED connected to an ESP32-S3. The app sends the same HTTP request format as the companion ESP32 sketch:

`GET http://192.168.4.1/set?color=RRGGBB&brightness=0..100`

## Features
- Persian / English interface toggle
- RGB channel controls and live color preview
- Brightness control
- Sends color to ESP32-S3 over its local Wi-Fi access point
- No internet connection required after installation

## Build APK with GitHub Actions
1. Create a GitHub repository.
2. Upload the **contents** of this project ZIP (not the ZIP file itself).
3. Make sure `.github/workflows/blank.yml` is included.
4. Open the repository's **Actions** tab.
5. Select **Build NOVA RGB APK** and click **Run workflow**, or push to `main`.
6. Open the completed workflow run, find **Artifacts**, and download `NOVA-RGB-debug-apk`.
7. Extract the artifact ZIP to get `app-debug.apk`, then install it on your Android phone.

## Connect the app to ESP32
1. Flash the matching ESP32-S3 RGB controller sketch.
2. On the phone, connect to Wi-Fi `NOVA-RGB` (password `12345678`).
3. If Android warns that the Wi-Fi has no internet, choose to remain connected.
4. Open NOVA RGB and adjust the color/brightness.
5. Tap Apply color.

## Compatibility
The ESP32 sketch must expose `/set` and accept `color` as six hexadecimal RGB characters and `brightness` from 0 to 100. The app targets Android 6.0+ (API 23+). This is a debug APK for testing, not a Play Store release.
