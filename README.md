# FaaBox (Part 1)

Native Android cinematic movie and series discovery app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Clean Architecture + MVVM**, **Room**, **DataStore**, **Retrofit**, **Moshi**, and **Coil**.

- **App Name:** FaaBox
- **Application ID:** `com.tkofficial.faabox`
- **Developer Credit:** Mr TK
- **Backend Base URL:** `https://mrtkmovieapi.tk-anis18.workers.dev/`

## Implemented in Part 1
- **3D Soft Color + Liquid Glass Design System** with 8 named theme presets (**Emerald Soft**, **Pure White**, **Obsidian Black**, **Ocean Blue**, **Royal Pink**, **Violet Aura**, **Sunset Coral**, **Silver Frost**) plus **System** and custom accent swatches.
- **Reduced visual effects** toggle and granular **Animations** controls (master toggle + transitions, card/button feedback, popups, hero banner motion, loading shimmer, parallax).
- **Custom typography** bundled locally (`Outfit`, `Inter`, and `Hind Siliguri` for crisp Bangla rendering).
- **Bilingual Localization:** Live **English** and **Bangla (`bn`)** language switch persisted via DataStore.
- **5-Destination Liquid Glass Bottom Bar:** Home, Discover, My List, Downloads, Profile.
- **Live Verified API Integration:** Home, Trending, Browse/Filter (Genre, Country, Year, Sort + pagination), Search + Suggestions, Title Details, Seasons/Episodes, Cast & Crew bio sheet (`/api/staff/:id` + `/works`), Related Titles, Live Stream Verification, and Health Check.
- **Offline-first Home Cache:** Caches `/api/home` and `/api/trending` JSON in Room and shows an offline indicator banner when unreachable.
- **Local-only Profile & Privacy:** Editable display name, Android Photo Picker avatar copied to app-private storage, My List (Room), Watch History (Room), Search History (Room), cache usage/clear, and salted SHA-256 **4-digit PIN App Lock**.

## Deferred to Part 2 (Explicitly Gated)
- Native **AndroidX Media3 / ExoPlayer** playback (currently disabled with live stream verification status because tested API stream responses point to HTML preview player URLs rather than verified direct media).
- Online downloads & WorkManager download queue (disabled until permitted direct media delivery is verified).

## Architecture
- `core/` — Theme presets, typography, animations, liquid-glass components, localization, PIN security, config.
- `domain/model/` — Pure Kotlin domain models.
- `data/remote/` — Retrofit service, defensive Moshi DTOs, sanitizing mappers.
- `data/local/` — Room database (`favorites`, `watch_history`, `search_history`, `download_tasks`, `api_cache`) & DataStore preferences.
- `data/repository/` — Unified `FaaBoxRepository`.
- `feature/` — Splash, Onboarding, Home, Discover, Search, Details, My List, Downloads, History, Profile, Settings, Security, Help, About.
- `navigation/` — Navigation Compose graph.
- `di/` — Manual `AppContainer` dependency injection (lightweight, fast build, zero annotation-processor overhead).

## Verification
See `docs/API_CAPABILITY_MATRIX.md` for live-tested API endpoint evidence.
Run unit & Robolectric tests with:
```bash
./gradlew :app:testDebugUnitTest
```
