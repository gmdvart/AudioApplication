
<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png" width="110" alt="Xpress icon">
</p>

<h1 align="center">Xpress</h1>

<p align="center">
  A native Android music player built with Kotlin and Media3.
</p>

## Overview

Xpress is a native Android application for local music playback,
featuring compact and expanded player interfaces, swipe-based
track navigation, and a responsive music library.

The project focuses on Android development practices, reactive
state management, media playback architecture, and native
UI interactions.

## Features

- Local music library powered by MediaStore
- Background audio playback
- Compact and expanded player interfaces
- Swipe-based track navigation
- Playback controls and track seeking
- Real-time playback progress
- Album artwork with fallback placeholders
- Animated playback indicator
- Light and dark themes
- Portrait and landscape layouts
- Edge-to-edge display support
- Android system media controls

## Tech Stack

| Category | Technology |
|---|---|
| Language | Kotlin |
| UI | XML, ViewBinding, Material Components |
| Architecture | MVVM, Clean Architecture principles |
| Media playback | AndroidX Media3, ExoPlayer |
| Dependency injection | Dagger 2 |
| Asynchronous programming | Kotlin Coroutines, Flow, StateFlow |
| UI components | RecyclerView, ViewPager2, DiffUtil, BottomSheetBehavior |
| Image loading | Coil |
| Build system | Gradle Kotlin DSL |

## Architecture

The application is organized into three main layers:

- **Presentation** — Activities, ViewModels, UI controllers,
  adapters, and reactive UI state.
- **Domain** — Use cases and application models.
- **Data** — Local media access, repositories, and media
  service communication.

The playback engine runs inside a MediaLibraryService.
The application communicates with the media service through
MediaBrowser and observes playback state using StateFlow.

## Getting Started

### Requirements

- Android Studio
- JDK 17
- Android SDK 34
- Android 8.0 (API 26) or higher

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/gmdvart/AudioApplication.git
   ```

2. Open the project in Android Studio.
3. Synchronize Gradle dependencies.
4. Build and run the application.
5. Grant access to local audio files.

## Author

Developed by [Artyom Vlasenko](https://github.com/gmdvart).
