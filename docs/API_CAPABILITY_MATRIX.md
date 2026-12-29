# FaaBox — API Capability Matrix (Part 2 Verified)

Live-probed against `https://mrtkmovieapi.tk-anis18.workers.dev/` on `2026-12-28`.

| Route | Method | Parameters | Tested Status / Headers | Supported? | App Mapping |
|---|---|---|---|---|---|
| `/api/health` | GET | none | `200 OK`, `{ ok: true, data: { status: "ok", time } }` | Yes | Help & Server Status live check |
| `/api` | GET | none | `200 OK`, endpoint directory JSON | Yes | Discovery verification |
| `/api/home` | GET | none | `200 OK`, `sections: [{ items }]` (contains `type:"other"` / `id:"0"` promo item) | Yes | Defensive mapper filters promos → Home rails + Room cache |
| `/api/trending` | GET | none | `200 OK`, `hotSearches`, `categories` | Yes | Hero banner, Trending rail, Hot Search pills |
| `/api/search` | GET | `q`, `page`, `per_page` | `200 OK` valid; `400` when `q` empty | Yes | Debounced Search with local Room history |
| `/api/suggest` | GET | `q` | `200 OK`, `{ items: [{ type, word }] }` | Yes | Live search suggestions |
| `/api/browse` | GET | `genre`, `country`, `year`, `sort`, `page`, `per_page` | `200 OK`, `pageInfo` + `items` | Yes | Discover filters & infinite pagination |
| `/api/ranking` | GET | `list_id` | `200 OK`, `{ items: [] }` for `list_id=1` | Partial | Empty for tested ID; not fabricated |
| `/api/title/:id` | GET | path `id` | `200 OK` valid; `404` invalid ID JSON envelope | Yes | DetailsScreen metadata, genres, rating, dubs |
| `/api/related/:id` | GET | path `id` | `200 OK`, `{ items }` | Yes | Related Titles rail |
| `/api/staff/:id` | GET | path `id` | `200 OK`, `{ id, name, role, bio, photo }` | Yes | Staff Bio modal sheet |
| `/api/staff/:id/works` | GET | path `id`, `page`, `per_page` | `200 OK`, paged filmography | Yes | Known For rail inside Staff Bio sheet |
| `/api/seasons/:id` | GET | path `id` | `200 OK`, `seasons: [{ season, maxEpisode, episodes, resolutions }]` | Yes | Season & Episode chips |
| `/api/streams/:id` | GET | `season`, `episode` | `200 OK`, `hasResource`, `vipLocked`, `streams` | Yes | Validates resource availability & vipLock |
| `/api/media/:id` | GET | `season`, `episode` | `200 OK` & **`206 Partial Content`** (`Content-Type: video/mp4`, `Accept-Ranges: bytes`, `Content-Range: bytes 0-1023/824720`, `ftypisom` MP4 header) | Yes (Preview MP4) | Native Media3 ExoPlayer & OkHttp Range/206 downloader |
| `/api/play/:id` | GET | `season`, `episode` | `302` redirect to `/api/player/:id` | HTML only | Not used natively; `/api/media/:id` is used instead |
| `/api/player/:id` | GET | `season`, `episode` | `200 OK`, `text/html` player page | HTML only | Rejected by MediaFileValidator; never downloaded |
| `/api/download/:id` | GET | `season`, `episode` | **`503 Service Unavailable`** (`"download service not configured"`) | No | Explicitly bypassed; documented in UI & limitations |
| `/api/subtitles/:id` | GET | `season`, `episode` | `200 OK`, `{ subtitles: [] }` on tested titles | Empty | External `.srt`/`.vtt` import supported via SAF in Player |
| `/api/image` | GET | `u` (base64) | `200 OK`, `image/jpeg`, `Cache-Control: public, max-age=86400` | Yes | Coil cached image loading (~4.3 MB high-res posters) |
| `/api/watch` | GET | `id` or `q`, `season`, `episode` | `200 OK`, combined payload | Yes | Verified available |
