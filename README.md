# HomeCinema Launcher

A clean, minimal, vibrant Android TV launcher for **Nvidia Shield TV Pro** built with **Jetpack Compose for TV** and **Material3**.

## Features

- **Pinned Apps Row** — Kodi, YouTube, Netflix, Prime Video, Stremio, Proton VPN (configurable)
- **Episodes Row** — Merged Trakt.tv Calendar + Simkl Watchlist/Upcoming with TMDB posters
- **OAuth Device Flow** — On-TV authorization for Trakt and Simkl (no keyboard needed)
- **Stremio Deep-Linking** — Click episode → opens in Stremio with fallback chain
- **Vibrant Theming** — Electric Cyan default, 5 accent colors, smooth focus animations
- **Background Sync** — WorkManager refreshes episodes every 4/12/24 hours
- **Settings** — Reorder/hide apps, toggle rows, accent picker, sync interval

## Screenshots

*(Add screenshots after build)*

## Build & Install

### Prerequisites
- **Android Studio** (Ladybug 2024.2+ or later)
- **JDK 21**
- **Android SDK** (API 35, Build Tools 35.0.0)
- **Nvidia Shield TV Pro** with Developer Options → Network Debugging enabled

### Build
1. Open `/home/clay/homecinema` in Android Studio
2. Let Gradle sync (downloads Compose BOM, TV libraries, Coil, OkHttp, Moshi, DataStore)
3. **Build → Build Bundle(s) / APK(s) → Build APK(s)**
4. Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

### Install on Shield
```bash
# Connect via ADB (replace with your Shield IP)
adb connect 192.168.x.x:5555

# Install
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Set as Default Launcher
1. Press **Home** on Shield remote
2. Select **HomeCinema** from the launcher picker
3. Choose **Always**

## Configuration

### API Credentials (Required for Episodes Row)

Create `local.properties` in project root (copy from `local.properties.example`):

```properties
# Trakt.tv - Create app at https://trakt.tv/oauth/applications/new
TRAKT_CLIENT_ID=your_client_id
TRAKT_CLIENT_SECRET=your_client_secret

# Simkl - Create app at https://simkl.com/settings/developer/new/
SIMKL_CLIENT_ID=your_client_id
SIMKL_CLIENT_SECRET=your_client_secret

# TMDB (for posters) - Create at https://www.themoviedb.org/settings/api
TMDB_API_KEY=your_api_key
```

**Trakt Setup:**
1. Create Trakt API app → Redirect URI: `urn:ietf:wg:oauth:2.0:oob`
2. Add Client ID/Secret to `local.properties`
3. On Shield: Settings → Accounts → Connect Trakt → enter code at `trakt.tv/activate`

**Simkl Setup:**
1. Create Simkl API app
2. Add credentials to `local.properties`
3. On Shield: Settings → Accounts → Connect Simkl

### Stremio Deep-Link Tuning

The launcher tries these URI schemes in order:
1. `stremio://detail/series/{imdb}/{imdb}:{season}:{episode}` (episode-specific)
2. `stremio://detail/series/{imdb}` (show detail)
3. `stremio://` (app launch)

If your Stremio version uses a different scheme, adjust in Settings → Advanced (future) or edit `StremioDeepLink.kt`.

## Project Structure

```
homecinema/
├── app/
│   ├── build.gradle.kts
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/clay/homecinema/
│   │   │   ├── MainActivity.kt
│   │   │   ├── MainViewModel.kt
│   │   │   ├── data/
│   │   │   │   ├── AppLauncher.kt
│   │   │   │   ├── AppConfigStore.kt
│   │   │   │   ├── TokenStore.kt
│   │   │   │   ├── trakt/
│   │   │   │   ├── simkl/
│   │   │   │   └── episodes/
│   │   │   ├── model/
│   │   │   │   └── Models.kt
│   │   │   ├── ui/
│   │   │   │   ├── HomeScreen.kt
│   │   │   │   ├── AppsRow.kt
│   │   │   │   ├── EpisodesRow.kt
│   │   │   │   ├── AuthScreen.kt
│   │   │   │   ├── cards/
│   │   │   │   ├── settings/
│   │   │   │   └── theme/
│   │   │   └── util/
│   │   └── res/
└── gradle/libs.versions.toml
```

## Development

### Key Dependencies
- `androidx.tv:tv-foundation:1.3.0` + `tv-material3:1.3.0` — Compose for TV
- `coil-compose:2.6.0` — Image loading with caching
- `okhttp:4.12.0` + `moshi:1.15.1` — Networking & JSON
- `datastore-preferences:1.1.1` — Encrypted token storage
- `work-runtime-ktx:2.9.1` — Background sync

### Commands
```bash
# Clean build
./gradlew clean assembleDebug

# Run lint
./gradlew lint

# Run tests
./gradlew test
```

## Troubleshooting

| Issue | Fix |
|-------|-----|
| "App not installed" shown for apps | App package name differs on your Shield. Update `PinnedApp.DEFAULT_APPS` in `Models.kt` |
| Episodes not loading | Check `local.properties` credentials, ensure OAuth completed |
| Stremio doesn't open episode | Try different URI format in `StremioDeepLink.kt`; check Stremio version |
| Build fails | Ensure JDK 21, Android SDK 35, and `local.properties` has `sdk.dir` |
| Focus not working | Ensure `TvLazyRow`/`TvLazyColumn` used, not regular `LazyRow` |

## Credits

- Built with [Jetpack Compose for TV](https://developer.android.com/tv/compose)
- Images via [TMDB API](https://www.themoviedb.org/documentation/api)
- Episode data from [Trakt.tv](https://trakt.docs.apiary.io/) & [Simkl](https://simkl.docs.apiary.io/)
- Deep-linking to [Stremio](https://www.stremio.com/)

## License

Personal use only. Not for Play Store distribution (uses `QUERY_ALL_PACKAGES`).