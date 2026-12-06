# 🔐 ampwGEN for Android

**Memorable, hand-typeable passphrases — generated 100% locally on your Android device.**

Native Android app (`com.ampwgen_android`) with 1:1 feature and design parity with the [ampwGEN](https://ampwgen.pwrusr.com) browser extension and web generator.

---

## 📱 Download & Install (End-Users)

- **Google Play Store:** *Coming soon (store listing under review — link pending)*
- **Direct APK Sideload:** Download the signed `ampwgen-android-1.0.0.apk` from the [**GitHub Releases**](../../releases) page.
- **Web & Browser Extensions:** Visit [ampwgen.pwrusr.com](https://ampwgen.pwrusr.com).

---

## ✨ Highlights (`v1.0.0`)

- 🔒 **Zero Permissions, 100% Offline:** Declares **zero** Android permissions (not even `INTERNET`). The OS itself guarantees zero network calls, zero analytics, and zero telemetry.
- 🎲 **Cryptographic Randomness:** Uses Android's `java.security.SecureRandom` with a bundled **7,776-word** EFF-style dictionary.
- ⚡ **Instant Launch:** Generates a ready-to-use passphrase the moment you open the app, with one-tap regeneration and copy.
- 🛡️ **Android 13+ Sensitive Clipboard Masking:** Automatically marks copied passphrases as sensitive on Android 13+ so the OS hides them from clipboard previews (fully compatible with Android 8.0+).
- 🎛️ **Customizable:** Choose **1–6 words** (with MFA guidance for 1–2 words) and a **random or fixed separator** (`- = @ # $ _ : ,`), paired with a 4-digit number (`1000–9999`) and 3 easy-to-type trailing symbols.
- 🖥️ **Modern Android & Desktop-Class Ready:** Supports Android 8.0+ (API 26+), 1Hz–240Hz dynamic refresh rate displays (zero idle redraws / zero background battery drain), floating resizable windows, and **Samsung DeX** (external keyboard & mouse hover).

---

## 🛠️ Building from Source (Developers)

### Prerequisites
- Android Studio (or JDK 17/21 + Android SDK)
- Android SDK `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`

### Commands
```powershell
# Run JVM unit tests (verifies 7,776-word list, separators, bounds & 1,200+ samples)
.\gradlew.bat testDebugUnitTest

# Build debug APK
.\gradlew.bat assembleDebug

# First-time local signing setup (creates gitignored release.keystore)
.\scripts\build-release.ps1 -InitKeystore

# Build signed release AAB (Google Play) + APK (sideload) into ..\ampwgen-releases\
.\scripts\build-release.ps1
```

---

## ☕ Support & Links

- 🌐 Website: [ampwgen.pwrusr.com](https://ampwgen.pwrusr.com)
- 💻 Source Code: [github.com/amatesi](https://github.com/amatesi)
- ☕ Support Development: [ko-fi.com/amatesi](https://ko-fi.com/amatesi)

---

## 📄 License

Apache-2.0 — see [LICENSE.txt](LICENSE.txt).
