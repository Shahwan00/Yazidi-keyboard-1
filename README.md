# Ezidi Native Keyboard

Android native input method project for Ezidi, Arabic, English, number/symbol and emoji input.

**Package:** `com.shahwan.ezidikeyboard`

## Project structure
The Android application module is in `app/`. Kotlin sources, manifest and resources are under `app/src/main/`.

## Build
GitHub Actions runs a debug APK build on pushes and pull requests to `main`, or manually from **Actions → Build Ezidi Keyboard APK**. The APK is uploaded as the workflow artifact `ezidi-keyboard-debug-apk`.

The project uses JDK 17, Gradle 8.9, Android Gradle Plugin 8.7.3 and Kotlin 2.0.21.

## Enable on Android
Install the debug APK, open the app, tap **Open Keyboard Settings**, enable Ezidi Keyboard, then choose it from the keyboard picker.

## Notes
- This is an initial implementation. Verify Ezidi alphabet ordering and punctuation with a language specialist before release.
- The target device must have font support for the Yezidi Unicode characters.
- Backspace currently deletes one UTF-16 code unit; emoji-aware deletion is a follow-up improvement.
- This workflow creates a debug APK. Configure a private signing keystore through GitHub Actions Secrets for signed release builds.
