# NDS Music Player

A cross-platform Nintendo DS music player built with Kotlin Multiplatform. Load any `.nds` ROM and browse, search, and
play its full soundtrack — on iOS, Android, and desktop.

[![iOS](https://img.shields.io/badge/iOS-16%2B-black?logo=apple)](https://apps.apple.com/app/nds-music-player/id6760873349)
[![Android](https://img.shields.io/badge/Android-7%2B-green?logo=android)](https://play.google.com/store/apps/details?id=me.nathanfallet.ndsmusicplayer)
[![Desktop](https://img.shields.io/badge/Desktop-JVM-blue?logo=openjdk)](https://github.com/kotlinds/nds-music-player/releases)

---

## Download

| Platform                          | Link                                                                                                  |
|-----------------------------------|-------------------------------------------------------------------------------------------------------|
| iOS (App Store)                   | [Download on the App Store](https://apps.apple.com/app/nds-music-player/id6760873349)                 |
| Android (Google Play)             | [Get it on Google Play](https://play.google.com/store/apps/details?id=me.nathanfallet.ndsmusicplayer) |
| Desktop (macOS / Linux / Windows) | [GitHub Releases](https://github.com/kotlinds/nds-music-player/releases)                              |

---

## Features

- **Open any `.nds` ROM** — drag-and-drop or use the file picker on every platform
- **Browse the full soundtrack** — tracks are grouped by SDAT sound archive within the ROM
- **Search** — filter tracks instantly by name across all archives
- **Full playback controls** — play, pause, resume, stop, next, and previous
- **Configurable loop count** — choose how many times each track loops before advancing
- **Auto-advance** — plays the next track automatically when one finishes; silently skips unplayable tracks
- **Lock screen & Now Playing** — artwork-free Now Playing card with remote controls on iOS
- **Background audio** — keeps playing when the screen is off (iOS)
- **High-quality audio** — powered by FluidSynth for faithful SF2 soundfont rendering

---

## Tech Stack

| Layer                         | Library                                                                                                 |
|-------------------------------|---------------------------------------------------------------------------------------------------------|
| UI                            | [Compose Multiplatform 1.10](https://www.jetbrains.com/compose-multiplatform/)                          |
| Architecture                  | [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) + ViewModel + Clean Architecture |
| NDS parsing & MIDI generation | [kotlinds](https://github.com/kotlinds/kotlinds)                                                        |
| Audio engine                  | [fluidsynth-kmp](https://github.com/kotlinds/fluidsynth-kmp) — FluidSynth wrapped for KMP               |
| Dependency injection          | [Koin](https://insert-koin.io/)                                                                         |

### How it works

1. **Parse** — `kotlinds` reads the ROM binary, extracts all SDAT sound archives, and exposes the track list
2. **Convert** — each track is converted on-demand to a standard MIDI file + SF2 soundfont
3. **Render** — `fluidsynth-kmp` feeds the MIDI and SF2 to FluidSynth, producing high-quality PCM audio on all platforms

---

## Building from Source

**Prerequisites:** JDK 17+, Android SDK, Xcode 16+ (for iOS)

```bash
git clone https://github.com/nathanfallet/nds-music-player
cd nds-music-player
```

### Android

```bash
./gradlew :composeApp:assembleDebug
```

### Desktop (JVM)

```bash
./gradlew :composeApp:run
```

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run on a simulator or device.
Or via Gradle:

```bash
./gradlew :composeApp:embedAndSignAppleFrameworkForXcode
```

---

## Project Structure

```
composeApp/
├── commonMain/       # Shared UI, ViewModel, domain logic, AudioPlayer
├── iosMain/          # iOS audio session, Now Playing, lock screen controls
├── androidMain/      # Android entry point
└── jvmMain/          # Desktop entry point
iosApp/               # Xcode project / Swift entry point
```
