# Ephemeris Android APK

This branch adds a lightweight, zero-dependency Android WebView wrapper around the existing offline web app (`index.html` + `vendor/swisseph/`). It requires no Node/npm, Capacitor, or Gradle Maven downloads to build—only OpenJDK and the Android SDK build-tools.

## Prebuilt APK

- **`dist/ephemeris-v1.6.6.apk`** — debug-signed, `zipalign`ed, ready to sideload on Android 7.0+ (`minSdk 24`, `targetSdk 35`).

### Installing on Android

1. Download `dist/ephemeris-v1.6.6.apk` on your Android device.
2. Open the downloaded file and allow installing from your browser/file manager if prompted ("Install unknown apps").
3. Launch **Ephemeris**. Location permission is optional and only used to calculate the local ASC/house data; everything else (including Swiss Ephemeris `1800–2399` and Tarot decan draw) runs completely offline.

## Rebuilding

```bash
chmod +x android/build-apk.sh
./android/build-apk.sh
```

The script automatically copies `index.html`, `manifest.json`, icons, and `vendor/swisseph/` into the APK's `assets/www/` directory and serves them locally from `https://appassets.androidplatform.net/` inside Android `WebView` with proper MIME types (`application/wasm`, `application/javascript`, etc.).
