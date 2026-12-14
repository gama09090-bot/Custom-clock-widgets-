# My Offline Launcher

Ek clean, lightweight aur 100% offline Android launcher build — bina kisi ads, tracking, ya external website links ke.

## Mukhya Features

- **100% Offline aur Ad-Free:** App mein koi `INTERNET` ya `ACCESS_NETWORK_STATE` permission nahi hai, aur koi ads ya tracking SDK nahi hai.
- **No External Links:** Settings aur About/Licenses ke andar ke external website aur browser redirect links build ke dauran automatically remove/disable ho jaate hain.
- **Custom Branding:** GitHub Actions chalate waqt aap apna khud ka App Name aur Package ID set kar sakte hain.
- **Custom Clock aur Home Screen:** Custom clock widget, fonts, icons, folders, alphabetical app drawer, media controls aur light/dark themes support karta hai.
- **Compatibility:** Android 9 (API 28) ya usse naye Android phones aur tablets par kaam karta hai.

## Repository Structure

Is repository ko simple rakhne ke liye bas ye 3 files rakhni hain:

- `GraceLauncher-master (1).zip` (repo root mein — unzip karne ki zaroorat nahi)
- `README.md` (repo root mein)
- `.github/workflows/build-apk.yml` (GitHub Actions workflow file)

## GitHub se Direct APK Kaise Banayein

1. Repository ke **Settings → Actions → General → Workflow permissions** mein **Read and write permissions** select karke Save karein.
2. **Actions** tab kholein aur **Build My Offline Launcher APK** par click karein.
3. **Run workflow** par tap karein:
   - **app_name:** Apne launcher ka naam likhein (jaise `My Launcher`).
   - **app_id:** Apna custom package ID rakhein (jaise `com.custom.mylauncher`).
   - **build_type:** `debug` (tez build) ya `release` (auto-signed, chhota size) chunein.
4. Build complete hone par bina unzip kiye seedhe `.apk` download karein:
   - **Releases** tab se direct `.apk` download karein, ya
   - Workflow run ke **Artifacts** section se direct `.apk` download karein.

## Install aur Default Home Set Karna

1. Download ki gayi `.apk` file par tap karke install karein.
2. Phone ki **Settings → Apps → Default apps → Home app** mein jakar apne naye launcher ko default select karein.

## Licence

Yeh personal build GNU General Public License v3.0 (GPL-3.0) ke under licensed open-source Android launcher codebase par based hai. Licence text app ke andar offline available hai.
