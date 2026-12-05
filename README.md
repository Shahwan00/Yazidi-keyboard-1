# Ezidi Native Keyboard

Android native input method project for Ezidi, Arabic, English, number/symbol and emoji input.

**Developer:** Shahwan Khalaf  
**Package:** `com.shahwan.ezidikeyboard`

## Build
GitHub Actions workflow `Build Ezidi Keyboard APK` builds a debug APK on pushes to `main` or manually via Actions > Run workflow.

## Enable on Android
Install APK, open app, tap **Open Keyboard Settings**, enable Ezidi Keyboard, then choose it from the keyboard picker.

## Notes
- Layout is an initial implementation; verify Ezidi alphabet ordering and punctuation with a language specialist before release.
- The system font on the target device must support the Yezidi Unicode characters. You can package a font only after confirming its license.
- Android system APIs use the `InputMethodService` framework.
- This is a debug APK workflow. For release builds, configure a private signing keystore through GitHub Actions Secrets.
- The Android source is authored for this project. Unicode character assignments are part of the Unicode standard.
