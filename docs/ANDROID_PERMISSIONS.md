# FaaBox — Android Permissions & Policy Matrix

FaaBox follows least-privilege permissions and Google Play Developer Program policies.

| Permission | Type | OS Version Behaviour | Trigger Timing | Denial Behaviour |
|---|---|---|---|---|
| `INTERNET` | Normal | Install-time | None | Required for API & streaming |
| `ACCESS_NETWORK_STATE` | Normal | Install-time | None | Used for connectivity diagnostics |
| `POST_NOTIFICATIONS` | Runtime | Android 13+ (API 33+) | Contextual dialog shown ONLY when user taps Download | Downloads still run inside app; progress shown in Downloads tab instead of status bar |
| `FOREGROUND_SERVICE` | Normal | API 28+ | Declared for `FaaBoxDownloadService` | Required by Android to run user-initiated downloads |
| `FOREGROUND_SERVICE_DATA_SYNC` | Normal | API 34+ | Paired with `foregroundServiceType="dataSync"` | Used strictly for download tasks (never misused as mediaPlayback) |
| `WAKE_LOCK` | Normal | Install-time | Active playback/download only | Keeps CPU awake briefly during transfer |

## Explicitly Omitted Broad Permissions
- **NO** `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE`
- **NO** `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` / `READ_MEDIA_AUDIO`
- **NO** `MANAGE_EXTERNAL_STORAGE`
- **NO** `CAMERA`, `RECORD_AUDIO`, `ACCESS_FINE_LOCATION`, `READ_CONTACTS`, or `USE_FINGERPRINT`

Zero-permission alternatives used instead:
- **Profile avatar:** Android Photo Picker (`ActivityResultContracts.PickVisualMedia`), copied to app-private `filesDir/avatars/`.
- **External subtitles:** Storage Access Framework (`ActivityResultContracts.OpenDocument`).
- **Downloads:** App-specific `filesDir/downloads/` (no storage permission needed on any Android version).
- **Biometrics:** AndroidX `BiometricPrompt` + `BiometricManager`.
