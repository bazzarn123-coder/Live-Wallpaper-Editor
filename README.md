# DroidWall Studio — Android wallpaper editor

This repository builds the **editor application**, not a separate APK for each wallpaper. The HTML editor is bundled in `app/src/main/assets/editor.html` and displayed inside the Android app's WebView.

## This update
- Keeps the reusable editor and the existing GitHub Actions APK workflow.
- Improves the native live-wallpaper renderer to more closely follow the editor's Cyber Grid, Cosmic Nebula, Liquid Aurora and Matrix Rain presets.
- Adds native wallpaper touch handling for Ripple, Repel, Attract and Sparkle modes (where applicable).
- Adds rotation-vector sensor movement and Android home-screen offset parallax.
- Uses the saved speed, density, colours, touch mode, frame rate and parallax depth settings.

## Known limitations
- This is an improvement pass, not a guarantee of pixel-identical rendering. The editor preview uses browser Canvas while the installed wallpaper uses Android Canvas; their rendering and screen scaling differ.
- Custom image/video uploads are not yet transferred from the editor WebView to the native wallpaper service. The custom-media preset therefore does not display uploaded media as a live wallpaper yet.
- Gyroscope/rotation-vector support depends on the device having that sensor. If it does not, phone-tilt movement will not be available; home-screen swipe parallax can still be supplied by the launcher.
- Android launchers differ in whether they deliver wallpaper touch events and horizontal offsets. Test on the target launcher/device.
- The editor loads Tailwind, Lucide and fonts from public CDNs, so an internet connection is needed for those resources.
- This source update has not been compiled or device-tested in this environment. Run the GitHub Actions workflow and install the new APK before relying on it.

## Update the existing GitHub repository
1. Keep your current repository as it is; do not delete it.
2. Extract this ZIP on your computer.
3. Upload/replace the files **inside** the extracted `Live-Wallpaper-Editor` folder at the repository root. In particular, replace `app/src/main/java/com/droidwall/studio/DroidWallWallpaperService.kt` and `README.md`. Keep `.github/workflows/build-apk.yml`.
4. Commit the changes.
5. Open **Actions** and wait for **Build DroidWall Studio APK** to finish.
6. Download the artifact `droidwall-studio-debug-apk`, extract it, and install `app-debug.apk`.

If GitHub reports a failed build, share the error log before making further changes.
