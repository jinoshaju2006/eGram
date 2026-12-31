# eGram

Android and Android TV Telegram video client prototype.

## Step 1: sign-in build

- Kotlin + Jetpack Compose
- Package: `com.evo.egram`
- Version: `1.3.0`
- TDLib-based Telegram authorization UI (QR and phone/code, including two-step password and email states)

### Configure Telegram API credentials

Create a `local.properties` file in the repository root (never commit it):

```properties
api_id=YOUR_API_ID
api_hash=YOUR_API_HASH
```

For GitHub Actions, add repository Actions secrets named `API_ID` and `API_HASH`.

### Build

Run the **Build eGram APK** workflow from the Actions tab. The debug APK is uploaded as the `eGram-apk` artifact.

This is an initial sign-in milestone, not the complete video player app.

APK builds are triggered automatically when changes are pushed to `main`.
