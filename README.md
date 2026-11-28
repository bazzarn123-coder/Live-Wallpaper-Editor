# DroidWall Studio — Android wallpaper editor

This repository builds the **editor application**, not a separate APK for each wallpaper. The original DroidWall Studio browser editor is bundled in `app/src/main/assets/editor.html` and displayed inside the Android app's WebView.

## What this first Android build includes
- Bundled wallpaper editor with the original five design presets and interactive preview.
- Editor settings are saved to app-private storage as they change.
- **Save & Apply Wallpaper** opens Android's live-wallpaper confirmation screen.
- Native live wallpaper renderer for Cyber Grid, Cosmic Nebula, Liquid Aurora and Matrix Rain.
- GitHub Actions builds a reusable `app-debug.apk` whenever code is pushed or the workflow is manually run.

## Important first-version limitations
- The browser editor preview is richer than the native live wallpaper renderer. Native custom-media mode currently falls back to an animated aurora; uploaded image/video media is not yet passed to the native wallpaper service.
- Touch effects, gyro parallax, and every preview detail are not yet implemented in the native service. The editor's on-screen preview still has its own interactions.
- The HTML editor loads Tailwind, Lucide and fonts from their public CDNs, so the editor needs an internet connection on first load / while using those resources.
- This source bundle has not been built on a real Android device in this environment. GitHub Actions is included to compile it; a successful CI run and device test are still required before calling it release-ready.

## Build on GitHub using a phone
1. Create a new empty repository.
2. Upload the **contents** of this folder (not the outer `droidwall-studio` folder) to the repository root. Include the hidden `.github/workflows/build-apk.yml` file and all `app/` folders.
3. Open the repository's **Actions** tab. Enable Actions if GitHub asks.
4. Select **Build DroidWall Studio APK** and tap **Run workflow** (or push a commit to trigger it).
5. Open the completed run and download the `droidwall-studio-debug-apk` artifact. Extract it to get `app-debug.apk`.

## Requirements
- Android 8.0 (API 26) or later.
- Android SDK compile level 35; GitHub Actions provisions the Android build tools through the Android Gradle Plugin.
- JDK 17 and Gradle 8.7 (the workflow installs these).
