# The 8 Bit Hero — Android WebView

This Android project wraps the original HTML game in a landscape, immersive WebView.

## Required game file

Place the complete game HTML at:

`app/src/main/assets/index.html`

Keep all game assets inline or place referenced local assets in the same assets directory.

## GitHub Actions

Run **Actions → Build The 8 Bit Hero Android APK → Run workflow**.

The APK is uploaded as the workflow artifact named `The-8-Bit-Hero-APK`.

## Stable signing key (one-time setup)

To make future APKs install as updates over the previous release, configure the same signing key in GitHub repository secrets. Create a keystore once on a trusted computer with JDK:

```bash
keytool -genkeypair -v -keystore release.jks -alias the8bithero -keyalg RSA -keysize 2048 -validity 10000
```

Convert it to Base64:

Linux/macOS:
```bash
base64 -w 0 release.jks > release.jks.base64
```

Windows PowerShell:
```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes('release.jks')) | Set-Content -NoNewline release.jks.base64
```

Add these repository secrets under **Settings → Secrets and variables → Actions**:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS` (for the command above: `the8bithero`)
- `ANDROID_KEY_PASSWORD`

Never commit the keystore or publish its passwords. Keep the same keystore for every future update. Increase `versionCode` in `app/build.gradle` for each update.

If the secrets are absent, the workflow still builds an unsigned APK for a first test install; it cannot update an already signed installation.
