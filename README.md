# Time Marker by Results.zone

**Time Marker by Results.zone** (previously, 3sport Time Marker) is a high precision watch with GPS and NTP synchronization. Its mark function records time stamps that are useful during sports events like racing for time tracking activities, which require time recording across different locations. Volume buttons can be used for marking - useful outdoors in winter!

[https://play.google.com/store/apps/details?id=org3.sport.timemarker.v1](https://play.google.com/store/apps/details?id=org3.sport.timemarker.v1)

 * Google Play Category: Sports, Tools, Lifestyle
 * App Store Category: Utilities, Lifestyle, Sports

## Screenshots

| Clock and markers | Flag a marker | Settings | About | Dark theme |
|:---:|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/1_main.png" width="160" alt="Main screen"> | <img src="docs/screenshots/2_flag_marker.png" width="160" alt="Flag a marker"> | <img src="docs/screenshots/3_settings.png" width="160" alt="Settings"> | <img src="docs/screenshots/4_about.png" width="160" alt="About"> | <img src="docs/screenshots/5_main_dark.png" width="160" alt="Dark theme"> |

<sub>Captured automatically on an Android 15 emulator by the CI <b>Screenshots</b> stage.</sub>

## Features

 * Millisecond clock with a live precision estimate (± ms)
 * Clock sync: Internet time (NTP), GPS, GPS + NTP, or off
 * Mark by tapping the clock, the **Mark** button, or the volume keys
 * Split time between consecutive markers
 * Flag markers (green, yellow, red, blue), share one or all markers as text, delete markers
 * Light and dark themes, edge-to-edge Material 3 design

## Building

The app lives in [`android/`](android): Kotlin, Jetpack Compose (Material 3), Android Gradle Plugin 9,
compile SDK 37, target SDK 36, min SDK 24 (Android 7.0).

```bash
cd android && ./gradlew :TimeMarker:assembleDebug
```

A release build is signed when the `TM_KEYSTORE_FILE`, `TM_KEYSTORE_PASSWORD`, `TM_KEY_ALIAS`
and `TM_KEY_PASSWORD` environment variables point to the upload keystore. Version code and
application id can be overridden with `-Ptm.versionCode=…` and `-Ptm.applicationId=…`.

## CI/CD

[`.github/workflows/android.yml`](.github/workflows/android.yml) runs three stages:

| Stage | When | What |
|---|---|---|
| **Build distro** | every push, pull request, manual run | Signed release AAB + APK, R8 mapping, debug and test APKs (artifacts) |
| **Deploy distro** | push to `main`, `v*` tags, manual run | Uploads the AAB to Google Play |
| **Screenshots** | after every build | Runs the app on an Android 15 emulator (Pixel 6) and captures screenshots (artifact `screenshots`, also pushed to the `ci-screenshots` branch) |

Configure in **Settings → Secrets and variables → Actions**:

| Secret | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | Upload keystore, `base64 -w0 upload.jks` |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Key alias |
| `ANDROID_KEY_PASSWORD` | Key password |
| `PLAY_SERVICE_ACCOUNT_JSON` | JSON key of a Google Cloud service account invited in Play Console with release permissions |

| Variable (optional) | Default | Meaning |
|---|---|---|
| `PLAY_PACKAGE_NAME` | `org3.sport.timemarker.v1` | Application id of the Play listing |
| `PLAY_TRACK` | `internal` | `internal`, `alpha`, `beta` or `production` |
| `PLAY_RELEASE_STATUS` | `completed` | `completed`, `draft`, `inProgress`, `halted` (use `draft` while the app has never been published) |
| `VERSION_CODE_OFFSET` | `100` | Version code = offset + workflow run number |

Release notes for Play are taken from [`distribution/whatsnew`](distribution/whatsnew).

## Support
E-mail: [time.marker@results.zone](mailto:time.marker@results.zone)
