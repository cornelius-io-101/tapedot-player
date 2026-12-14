# Architecture & Technical Documentation

## Project Structure

```text
tapedot/
├── app/
│   ├── build.gradle.kts                     # Module dependencies & Compose/Media3 config
│   └── src/main/
│       ├── AndroidManifest.xml              # Permissions & MediaSessionService declaration
│       ├── res/
│       │   ├── drawable/ic_launcher_vector.xml
│       │   ├── font/ndot_82.ttf             # Dot-matrix display font
│       │   └── mipmap-xxxhdpi/ic_launcher.png
│       └── java/com/example/tapedot/
│           ├── MainActivity.kt              # Entry point, Light/Dark theme state, Scaffold
│           ├── model/MusicModels.kt         # Song, Playlist, LibraryTab, SortOrder models
│           ├── data/
│           │   ├── LocalMusicRepository.kt  # MediaStore local audio scanner
│           │   └── UserPreferencesRepository.kt # DataStore persistence (theme, favorites, playlists)
│           ├── service/PlaybackService.kt   # Media3 ExoPlayer foreground playback service
│           ├── audio/EqualizerManager.kt    # Hardware 5-band Equalizer integration
│           ├── viewmodel/MusicViewModel.kt  # State management, queue, sleep timer
│           └── ui/
│               ├── theme/
│               │   ├── Theme.kt             # Strict Nothing monochrome Light & Dark schemes
│               │   └── Type.kt              # Ndot82 + Monospace typography definitions
│               ├── components/
│               │   ├── AnimatedCassette.kt  # Custom Canvas used-cassette renderer
│               │   └── MiniPlayer.kt        # Bottom library mini-player with mini cassette
│               └── screens/
│                   ├── NowPlayingScreen.kt  # Main cassette player, EQ dialog, queue sheet
│                   └── LibraryScreen.kt     # Searchable Songs, Albums, Artists, Folders, Playlists
├── docs/
│   ├── ARCHITECTURE.md
│   ├── ASSETS_SETUP.md
│   ├── BUILD_APK.md
│   └── images/                              # App icon & UI screenshots
└── README.md
```

---

## Design System (`Theme.kt` & `Type.kt`)

**tapedot** intentionally avoids complex color pickers or wallpaper extraction, adhering strictly to the Nothing visual guidelines:

| Token | Dark Mode | Light Mode | Usage |
| :--- | :--- | :--- | :--- |
| `background` | `#000000` | `#FFFFFF` | Primary canvas & navigation bar |
| `surface` | `#121212` | `#F5F5F5` | Cards, bottom sheets, mini-player |
| `onBackground` | `#FFFFFF` | `#000000` | Primary dot-matrix text & icons |
| `primary` | `#FF2E00` | `#FF2E00` | Signature red dot accent, active slider, favorite heart |

---

## Animated Used Cassette (`AnimatedCassette.kt`)

The cassette deck is drawn procedurally using Jetpack Compose `Canvas`:
1. **Weathered Shell & Scuffs:** Translucent dark/light shell with corner screws and subtle surface wear lines.
2. **Distressed Paper Label:** Displays the track title in `Ndot82`, artist name in uppercase monospace, `SIDE A` indicator, the signature red dot, and the custom imprint **`TAPEDOT IS AWESOME!`**.
3. **Physics-Inspired Tape Reels:** Uses `withFrameNanos` delta timing so reels accelerate/stop seamlessly without snapping angles, while dynamically adjusting the left and right tape-pack radii proportionally to track progress.
