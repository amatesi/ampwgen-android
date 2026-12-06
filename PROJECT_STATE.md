# ampwGEN Android (`com.ampwgen_android`) — Project State & Roadmap

*Last updated: 2026-12-06*

## Current Status
- **Version:** `1.0.0` (`versionCode = 2`, 1:1 feature parity with `ampwgen` browser extension `v1.0.0` and `ampwgen-web` `v1.0.0`)
- **App Name:** `ampwGEN`
- **Package Name:** `com.ampwgen_android`
- **SDK Targets:** `minSdk = 26` (Android 8.0+), `compileSdk = 36`, `targetSdk = 36`
- **Distribution:** Google Play (`andreamatesi@gmail.com`) + `..\ampwgen-releases\ampwgen-android-1.0.0.{aab,apk}`
- **Readiness:**
  - Native Kotlin + Jetpack Compose (Material 3) with zero Android permissions (not even `INTERNET`).
  - 100% local execution, zero telemetry/analytics, zero background services, zero idle redraws (1Hz–240Hz LTPO friendly).
  - Cryptographic randomness via `java.security.SecureRandom` (unbiased rejection sampling, 1:1 with `ampwgen.js`).
  - Wordlist verified: 7,776 unique words in `app/src/main/res/raw/wordlist.txt` (1:1 with `ampwgen`).
  - Design tokens, radial green gradient, frosted panel, magenta accents, adaptive launcher icon, and vector `ampwGEN` logo ported 1:1 from `ampwgen-web`.
  - Responsive layout supporting phones, tablets, floating resizable Android windows, and Samsung DeX (mouse hover + keyboard focus).
  - Android 13+ (API 33+) sensitive clipboard masking (`ClipDescription.EXTRA_IS_SENSITIVE`) safely guarded for API 26–32 compatibility.
  - Automated JVM unit test suite (`PassphraseGeneratorTest.kt`) covering wordlist integrity, separators, bounds, and 1,000+ generated samples.
  - Release build script (`scripts/build-release.ps1`) exporting signed `.aab` and `.apk` to `..\ampwgen-releases\`.

---

## Immediate Next Steps (`v1.0.0` Launch)
1. **Generate Upload Keystore (one-time, local only):**
   - Run `scripts\build-release.ps1 -InitKeystore` (or `keytool`) to create `release.keystore` and `keystore.properties` (both `.gitignore`d — back up privately!).
2. **Build Signed Release Artifacts:**
   - Run `scripts\build-release.ps1` to output `..\ampwgen-releases\ampwgen-android-1.0.0.aab` and `..\ampwgen-releases\ampwgen-android-1.0.0.apk`.
3. **Publish to Google Play Console (`andreamatesi@gmail.com`):**
   - Create app `ampwGEN` (`com.ampwgen_android`), opt into Play App Signing, complete Data Safety ("No data collected or shared"), and upload `ampwgen-android-1.0.0.aab`.
4. **Publish to GitHub (`amatesi/ampwgen-android`):**
   - Commit `v1.0.0`, tag `v1.0.0`, push to `main`, and attach `ampwgen-android-1.0.0.apk` to the GitHub Release.
5. **Update `ampwgen-web`:**
   - Add the Google Play / Android App card to `.links-grid` on `ampwgen.pwrusr.com` once live.

---

## Roadmap (Synced with `ampwgen` Extension & `ampwgen-web`)

### `v1.0.1` — Slider Phrases & Store Links
- Sync `ampwgen` `v1.0.1` word-count-aware funny slider captions.
- Bump `versionName` to `1.0.1` (`versionCode = 2`), tag, and release.

### `v1.0.7` — UX Polish
- Mirror extension & web UX upgrades: keyboard shortcuts on DeX/external keyboards (`Enter`/`Space` to regenerate, `Ctrl+C` to copy), optional digits/symbols toggle, and subtle entropy indicator.

### `v1.1.0` — Persistent Settings
- Remember last chosen word count and separator locally via `SharedPreferences` / DataStore while staying 100% local and zero-permission.

### Future — Wear OS (Android Watches)
- Add a dedicated `:wear` module reusing `PassphraseGenerator` and `wordlist.txt` (already zero-Android-dependency and cleanly decoupled).
- Features tailored for watch-to-computer typing:
  - Circular Compose for Wear OS UI with large, high-contrast monospace passphrase display.
  - **"Keep screen on" toggle** (`WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON`) so users can comfortably read and type the passphrase into a computer without the watch dimming mid-entry.
  - Rotary crown / bezel support for adjusting word count (`1–6`) and tap-to-regenerate.
  - Optional Wear OS Tile for one-swipe passphrase generation.

### Long Term (`2.x.x`)
- Explore 100% local memorization mini-game / recall training synced with the `ampwgen` roadmap.
