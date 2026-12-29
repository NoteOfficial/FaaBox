# FaaBox GitHub Actions Automatic APK Build

This repository includes an automated GitHub Actions build workflow at `.github/workflows/android-build.yml`.

## Automatic Debug APK Build (Zero Setup Required)

1. Push this project to GitHub (`main` or `master` branch).
2. Open your repository on GitHub and click the **Actions** tab.
3. Select the **FaaBox Android APK Build** workflow run.
4. Once complete, download **`FaaBox-debug-apk`** from the **Artifacts** section and unzip to get `app-debug.apk`.

The workflow automatically:
- Sets up JDK 21 and Android SDK 37 (`platforms;android-37.0`)
- Restores `debug.keystore` from `debug.keystore.base64` (or generates a CI debug keystore if absent)
- Runs all unit and Robolectric Compose UI tests (`testDebugUnitTest`)
- Runs Android Lint (`lintDebug`)
- Builds the installable Debug APK (`assembleDebug`)
- Uploads the APK artifact for 30 days (and uploads test/lint reports if anything fails)

You can also trigger a build manually anytime via **Actions → FaaBox Android APK Build → Run workflow**.

## Optional Signed Release APK Build

To also build a signed Release APK automatically, add these three secrets in **Settings → Secrets and variables → Actions**:

- `KEYSTORE_BASE64`: Base64-encoded `.jks` keystore file (key alias must be `upload`)
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Key password

When all three secrets are present, the workflow automatically builds and uploads **`FaaBox-release-apk`**.

## Automatic GitHub Releases (Tags)

Push a version tag such as `v1.0.0` to automatically create a GitHub Release with the built APK(s) attached:

```bash
git tag v1.0.0
git push origin v1.0.0
```
