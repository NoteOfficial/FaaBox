# FaaBox — Test Report (Part 2)

- **Date:** 2026-12-28
- **Environment:** Linux cloud build container (JDK + Gradle Kotlin DSL + Robolectric API 36; no Android Emulator/ADB available).
- **Gradle Test Command:** `./gradlew :app:testDebugUnitTest` → **BUILD SUCCESSFUL (13/13 tests passed)**

## Passed — Automated JVM & Robolectric Tests
| Suite | Test | Status |
|---|---|---|
| `FaaBoxUnitTest` | `mapper filters out promo other and empty id records` | PASS |
| `FaaBoxUnitTest` | `buildHomeFeed sanitizes sections and extracts hero and genres` | PASS |
| `FaaBoxUnitTest` | `all 8 named theme presets plus system resolve cleanly` | PASS |
| `FaaBoxPart2Test` | `media file validator accepts mp4 ftyp and webm ebml headers and rejects html` | PASS |
| `FaaBoxPart2Test` | `mime validator rejects html and json and accepts video mp4` | PASS |
| `FaaBoxPart2Test` | `stream verification gates vipLocked and no-resource titles` | PASS |
| `FaaBoxPart2Test` | `diagnostic log redacts query strings` | PASS |
| `FaaBoxPart2Test` | `download status parsing handles unknown safely` | PASS |
| `FaaBoxRobolectricTest` | `room persists favorites and search history` | PASS |
| `FaaBoxRobolectricTest` | `pin security hashes and verifies with salt` | PASS |
| `FaaBoxRobolectricTest` | `bangla and english strings load cleanly` | PASS |
| `ExampleRobolectricTest` | `read string from context` | PASS |
| `ExampleUnitTest` | baseline test | PASS |

## Passed — Live Backend API Verification (HTTP)
- `GET /api/health` → `200 OK`
- `GET /api` → `200 OK`
- `GET /api/home` → `200 OK` (promo `id=0` / `type=other` filtered)
- `GET /api/trending` → `200 OK`
- `GET /api/browse?genre=Action&year=2025&sort=popular&page=1` → `200 OK`
- `GET /api/search?q=avengers&page=1` → `200 OK`; empty `q` → `400`
- `GET /api/suggest?q=aven` → `200 OK`
- `GET /api/title/:id` → `200 OK`; invalid ID → `404`
- `GET /api/seasons/:id`, `/api/related/:id`, `/api/staff/:id`, `/api/staff/:id/works` → `200 OK`
- `GET /api/streams/:id` → `200 OK`
- `GET /api/media/:id` → `200 OK` & **`206 Partial Content`** (`video/mp4`, `Accept-Ranges: bytes`, `ftypisom` header)
- `GET /api/image?u=...` → `200 OK` (`image/jpeg`, `Cache-Control: public, max-age=86400`)
- `GET /api/download/:id` → **`503 Service Unavailable`** (`download service not configured`)

## Not Tested (Requires Physical Device / Emulator)
- Interactive touch gestures (double-tap seek, brightness/volume vertical swipe)
- Landscape rotation & Picture-in-Picture transition animations
- Hardware `BiometricPrompt` sensor interaction
- Runtime Android 13+ `POST_NOTIFICATIONS` system dialog presentation
- Frame timing / cold-start benchmarks on target 8 GB RAM Android 13 device
