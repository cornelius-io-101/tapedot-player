<div align="center">
  <img src="docs/images/app-icon.png" alt="tapedot App Icon" width="140" />
  <h1>TAPEDOT</h1>
  <p><strong>A minimalist local Android music player inspired by Nothing OS design language, featuring an interactive distressed cassette deck.</strong></p>
  <p>
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-black?style=flat-square" alt="Platform" />
    <img src="https://img.shields.io/badge/Kotlin-2.0-black?style=flat-square" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-black?style=flat-square" alt="Compose" />
    <img src="https://img.shields.io/badge/License-GPL--3.0-FF2E00?style=flat-square" alt="License" />
  </p>
</div>

---

## Overview

**tapedot** is an offline-first local music player for Android built with Kotlin, Jetpack Compose, and AndroidX Media3 (ExoPlayer). Inspired by the industrial monochrome aesthetic of **Nothing** and the feature richness of **Rhythm**, it replaces traditional static album artwork with a real-time **animated, weathered compact cassette** rendered directly on Canvas.

### Key Highlights

* **Nothing-Inspired Monochrome UI:** Strict black (`#000000`), pure white (`#FFFFFF`), neutral grays, and signature red (`#FF2E00`) accents—with a simple **Light / Dark Mode** toggle and zero color-clutter.
* **Dot-Matrix Typography (`Ndot82`):** Crisp dot-matrix headers paired with technical monospace metadata.
* **Animated Used Cassette Deck:**
  * Smoothly rotating tape reels driven by frame-accurate delta timing.
  * Realistic tape-pack transfer from left to right reel based on track playback progress.
  * Weathered, distressed paper label displaying track/artist info and **`TAPEDOT IS AWESOME!`**.
* **Full Local Library Management:** Browse by **Songs**, **Albums**, **Artists**, **Folders**, and **Custom Playlists** (including Favorites) with instant search and multi-criteria sorting.
* **Audiophile Playback Engine:** Powered by Media3 ExoPlayer with gapless playback, lock-screen media controls, Bluetooth headset handling, 5-band hardware Equalizer, variable playback speed (`0.5x`–`2.0x`), and Sleep Timer.

---

## Screenshots

<p align="center">
  <img src="docs/images/screenshot-player-dark.jpeg" alt="tapedot Now Playing Dark Mode" width="30%" />
  &nbsp;&nbsp;
  <img src="docs/images/screenshot-library-dark.jpeg" alt="tapedot Library View" width="30%" />
  &nbsp;&nbsp;
  <img src="docs/images/screenshot-player-light.jpeg" alt="tapedot Now Playing Light Mode" width="30%" />
</p>

| Now Playing (Dark Mode) | Library & Mini-Player | Now Playing (Light Mode) |
| :--- | :--- | :--- |
| Distressed cassette with rotating reels, `TAPEDOT IS AWESOME!` label, red progress slider & transport controls. | Instant search, dot-matrix category tabs (`SONGS`, `ALBUMS`, `ARTISTS`, `FOLDERS`, `PLAYLISTS`), and cassette mini-player. | High-contrast monochrome light theme with instant top-bar theme toggle. |

---

## Documentation

* [Architecture & Features Guide](docs/ARCHITECTURE.md)
* [Building the APK (Android Studio & CLI)](docs/BUILD_APK.md)
* [Typography & Assets Setup](docs/ASSETS_SETUP.md)

---

## Quick Start: Building an APK

```bash
git clone https://github.com/your-username/tapedot.git
cd tapedot
./gradlew assembleDebug
```

The compiled APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

See [docs/BUILD_APK.md](docs/BUILD_APK.md) for full instructions on Android Studio setup, `Ndot82` font installation, and signed release builds.

---

## License

Distributed under the **GNU General Public License v3.0 (GPL-3.0)**. See [LICENSE](LICENSE) for details.
