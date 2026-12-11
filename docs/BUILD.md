# Build DEKHO BOX

## Requirements

- JDK 17
- Android SDK: platform 36 and build-tools 35.0.0
- Android Studio or the command line

## Steps

1. Point Gradle to your SDK. Create `local.properties` in the project root:

   ```
   sdk.dir=/path/to/Android/Sdk
   ```

2. Add the release signing file. See [RELEASE_SIGNING.md](RELEASE_SIGNING.md). You can skip this step for a debug build.

3. Build a debug APK:

   ```
   ./gradlew assembleDebug
   ```

   The APK is in `app/build/outputs/apk/debug/`.

4. Build a release APK and AAB:

   ```
   ./gradlew assembleRelease bundleRelease
   ```

   The files are in `app/build/outputs/apk/release/` and `app/build/outputs/bundle/release/`.

   Note: R8 minification is disabled for release builds. The app is large and R8 needs a lot of memory. Turn `isMinifyEnabled` on for store builds when the build machine has enough RAM. See `gradle.properties` for the memory settings used here (`-Xmx3584m`, Kotlin compiler in-process).

## App identity

- Package ID: `com.akhil.dekhobox`
- App name: `DEKHO BOX`
- Version name: `1.0.0`, version code: `1`

The package ID must never change. A different package ID makes Android treat the app as a new app.

## Splash video

The opening animation is `app/src/main/res/raw/dekho_box_splash.mp4`. Replace this file with a new approved animation, then rebuild. Do not change the file name unless you also update `AppIgnitionSequence.kt`. The video plays through Media3 ExoPlayer and is scaled to fit without cropping. If playback fails, the static logo splash is shown.

## Install an update

The package ID is `com.akhil.dekhobox`. Android treats it as a new app, separate from the original project. After the first install, later DEKHO BOX builds install over it if the package ID and signing key do not change.

## Branding assets

| Asset | Path |
| --- | --- |
| Launcher icon, legacy | `app/src/main/res/mipmap-*/ic_launcher.png` |
| Adaptive icon foreground | `app/src/main/res/mipmap-*/ic_launcher_foreground.png` |
| Adaptive icon XML | `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` |
| In-app logo | `app/src/main/res/drawable/app_logo.png` |
| Developer photo | `app/src/main/res/drawable/developer_akhil_pal.jpg` |
| Splash video | `app/src/main/res/raw/dekho_box_splash.mp4` |
