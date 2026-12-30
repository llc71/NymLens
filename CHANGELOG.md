# Changelog

## [1.2.0] - 2026-12-30 (versionCode 3)
- Simpler app with three jobs: get text from a photo (camera, gallery or shared image) and copy or share it; translate it; search it on the web.
- Offline translation is back: ML Kit on-device translation with a simple From/To picker (Auto-detect, 50+ languages). Language packs (~30 MB each) download once after you agree; Google Translate on the web is offered as an online alternative, after asking.
- Web search with Google, Bing or DuckDuckGo, picked once in Settings; asks before the text goes online.
- Text readers: Auto, Latin, Chinese, Japanese, Korean and Hindi (Devanagari), all through Google Play services.
- New icon: a text card with a selected line and a translate badge (no camera look), with themed-icon layer and Android 12 splash.
- Settings: Contact section (X, Instagram, Email); downloaded language packs can be deleted.
- Fixed-size result screen: the photo, the Text/Translate sheet and its action bar keep their size; only the text scrolls.
- Removed: QR/barcode scanning, object labeling, image search, history (old history file is deleted on first start), link-safety checks, zoom, bundled Tesseract OCR and its data, bundled Inter font.
- APK 8.95 MB (1.1.0: 6.29 MB): +6.78 MB for the on-device translation engine, -4.1 MB from removing Tesseract and its data.


## [1.1.0] - 2026-12-29 (versionCode 2)
- Readable everywhere: all text now uses the theme's light colours (it was falling back to near-black on dark cards), Inter typeface, a Material 3 type scale, and plain-English labels and help texts.
- Gallery and shared photos open reliably: fixed the decoder that always failed, added ImageDecoder (HEIC/HEIF, WebP, AVIF), EXIF rotation, downsampling for 50 MP+ photos, a GetContent fallback, and sharing several images at once.
- Sharper camera: full-resolution stills (maximum quality), continuous autofocus, tap to focus and meter, pinch and 1x/2x zoom, flash that stays in sync. Text is read from the full photo, not the preview.
- Much smaller APK: ML Kit text, code and object recognition now come from Google Play services instead of being bundled; translation opens the user's translator app instead of bundling a 16 MB engine.
- New adaptive icon (with themed-icon layer) and splash screen.
- Result sheet with Copy, Share, Translate and Search; clearer loading, empty and error states.

## [1.0.0] - 2026-12-29 (versionCode 1)
First release: camera/gallery/share input with area selection; on-device OCR (Latin, Devanagari, Bangla via Tesseract, experimental ML Kit Bangla, Chinese/Japanese/Korean via Play services); tap-to-select words; on-device translation incl. Bengali ⇄ English; QR/barcode scanning with link safety check and Wi-Fi join; image labeling; opt-in online image search (Google Lens, Bing, Yandex); optional local history.
