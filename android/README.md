# Ephemeris Android APK

This branch adds a lightweight, zero-dependency Android WebView wrapper around the existing offline web app (`index.html` + `vendor/swisseph/`). It requires no Node/npm, Capacitor, or Gradle Maven downloads to build—only OpenJDK and the Android SDK build-tools.

## Prebuilt APK

- **`dist/ephemeris-v1.6.6.apk`** — debug-signed, `zipalign`ed, ready to sideload on Android 7.0+ (`minSdk 24`, `targetSdk 35`).

### Installing on Android

1. Download `dist/ephemeris-v1.6.6.apk` on your Android device.
2. Open the downloaded file and allow installing from your browser/file manager if prompted ("Install unknown apps").
3. Launch **Ephemeris**. Location permission is optional and only used to calculate the local ASC/house data; everything else (including Swiss Ephemeris `1800–2399` and Tarot decan draw) runs completely offline.

### Adding the Home Screen Widget

1. Long-press an empty space on your Android home screen and open **Widgets**.
2. Find **Ephemeris** and drag the **4×1** widget onto your screen.
3. Open the app once to sync exact Swiss Ephemeris data for:
   - **Left:** Last Moon aspect — `[Moon]` `[aspect shape glyph]` `[Planet]` with zodiac sign glyphs flanking the timestamp
   - **Center (elevated hero shading):** Next Moon aspect (or Void of Course) — larger bold glyphs (e.g. Moon □ Sun) with zodiac sign glyphs and timestamp
   - **Right:** Rising sign (ASC) — AstroChart zodiac sign glyph with `deg°min′` (recalculates on widget refreshes using your cached coordinates)
4. All zodiac and planet glyphs in the widget use crisp vector paths extracted from [AstroDraw/AstroChart](https://github.com/AstroDraw/AstroChart) (MIT license), alongside vector shape glyphs for conjunction, sextile, square, trine, and opposition. The main `index.html` app is unchanged.
5. The three sections sit in one unified row separated only by tapered vertical hairlines that do not touch the card borders, with light and dark theme support.

## Rebuilding

```bash
chmod +x android/build-apk.sh
./android/build-apk.sh
```

The script automatically copies `index.html`, `manifest.json`, icons, and `vendor/swisseph/` into the APK's `assets/www/` directory (injecting the `AndroidWidgetBridge` sync hook into the staged copy without modifying the repo's `index.html`) and serves them locally from `https://appassets.androidplatform.net/` inside Android `WebView` with proper MIME types (`application/wasm`, `application/javascript`, etc.).
