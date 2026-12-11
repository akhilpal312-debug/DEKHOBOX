# DEKHO BOX release signing

Every future update must use the same package ID and the same signing key. If either changes, Android refuses the update and users must uninstall the app.

## Files

- Keystore: `keystore/dekhobox-release.jks` (alias `dekhobox`, RSA 4096, valid 30 years)
- Password file: `keystore.properties` (not in Git; listed in `.gitignore`)

`keystore.properties` has these keys:

```
storeFile=keystore/dekhobox-release.jks
storePassword=<store password>
keyAlias=dekhobox
keyPassword=<key password>
```

The Gradle build reads this file for the `release` signing config. If the file is absent, no release signing config is set and the release build is unsigned.

## Rules

1. Keep a backup of the keystore and the passwords in a safe place. If you lose them, you cannot update the installed app.
2. Never commit the keystore or the passwords. Never put them in a public repository, chat or screenshot.
3. Do not create a new keystore for a later release. Use the same one for every update.
4. Keep `applicationId = "com.akhil.dekhobox"` and `versionCode` increasing.

## Publish an update

1. Raise `versionCode` by 1 in `app/build.gradle.kts`. Raise `versionName` when the user-visible version changes.
2. Build:

   ```
   ./gradlew assembleRelease bundleRelease
   ```

3. Check the signing with:

   ```
   $ANDROID_HOME/build-tools/<version>/apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
   ```

4. Upload the AAB to Google Play, or publish the APK where users download it.
5. Test the update on a device that already has DEKHO BOX installed. It must install over the old version without uninstalling.

## Important Android limitation

The package ID is new, so Android sees DEKHO BOX as a separate app from the original Euthopiar app. Data of the old app is not moved automatically. After the first DEKHO BOX install, later DEKHO BOX updates install normally while the package ID and signing key stay the same.
