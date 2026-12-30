# NymLens

Read text from a photo, then copy, share, search or translate it. Text recognition and translation run on the phone.

- **Text from a photo**: take a photo (CameraX, full-resolution still, tap to focus, flash), pick one from the gallery (system photo picker, no storage permission; JPEG, PNG, WebP, HEIC/HEIF, AVIF; huge photos are downsampled while decoding), or share an image to NymLens from any app. ML Kit text recognition through Google Play services ("thin" clients): Latin, Chinese, Japanese, Korean and Devanagari. **Auto** picks the reader from the phone's language. Play services fetches each reader once, then it works offline.
- **Select, copy, share**: tap words on the photo to pick them, or press and hold the text to select. Copy and Share buttons.
- **Translate**: ML Kit on-device translation (50+ languages). Each language pack (~30 MB) is downloaded once, only after the user agrees; then translation works offline. "Auto-detect" uses ML Kit language identification (Play services thin client). Google Translate on the web is offered as an online alternative, after asking.
- **Search**: searches the text with the engine picked once in Settings (Google, Bing or DuckDuckGo) in the user's browser, after asking.
- **Settings**: "Ask before anything goes online" (on by default), search engine, downloaded language packs (delete), About, Contact.

Not included (removed in 1.2.0): QR/barcode scanning, object labeling, image search, history, link-safety checks, zoom, bundled Tesseract OCR.

## Privacy

No ads, no trackers, no analytics, no account, no history. Photos are never uploaded or stored (the camera file is deleted right after decoding). ML Kit's usage-logging transport (datatransport) is removed from the merged manifest. Permissions: `CAMERA`, `INTERNET` (reader and language-pack downloads; web search and web translation only when tapped) and `ACCESS_NETWORK_STATE` (added by ML Kit's model downloader).

## Build

Requirements: JDK 17 and the Android SDK (platform 37). The Gradle wrapper downloads Gradle 8.13.

```
./gradlew testReleaseUnitTest      # JVM unit tests
./gradlew lintRelease              # Android lint (NewApi is an error)
./gradlew assembleRelease          # release APK (unsigned unless SIGNING_* env vars are set)
```

Release signing reads `SIGNING_STORE_FILE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS` and `SIGNING_KEY_PASSWORD` from the environment. No key material is kept in this repository.

On aarch64 Linux hosts, set `android.aapt2FromMavenOverride` to an arm64 `aapt2` in `~/.gradle/gradle.properties`.

The APK contains 64-bit ARM (`arm64-v8a`) native code only. Most of its size (6.8 MB compressed, 16.4 MB installed) is ML Kit's on-device translation engine, which has no Play services variant.

## Design

- `design/icon.py` generates the launcher icon (adaptive foreground/background, monochrome themed layer, Android 12 splash icon) and SVG/PNG previews: a text card with a selected line and a translate badge.
- `design/site.py` generates the GitHub Pages site in `docs/` from the built APK (size and SHA-256).

## License

GNU General Public License v3.0 (see `LICENSE`). Google ML Kit is used under the ML Kit Terms of Service; AndroidX, CameraX and Jetpack Compose under Apache 2.0.
