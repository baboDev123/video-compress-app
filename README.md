# VideoEditor Pro

Production-ready Android Video Editor & Compressor built with **Kotlin**, **MVVM**, and **Clean Architecture**.

## Tech Stack

| Layer | Technology |
|-------|------------|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Async | Coroutines + Flow |
| Video Processing | FFmpeg Kit (maintained fork) |
| Playback | Media3 / ExoPlayer |
| Images | Coil |
| Local DB | Room |
| Preferences | DataStore |
| Background | WorkManager + Foreground Service |

## Features

- **Compression** — High/Medium/Low/Custom quality, resolution, bitrate, FPS, codec, batch mode, size estimation
- **Trim** — Interactive timeline with millisecond precision
- **Crop** — Free crop, aspect ratios (1:1, 4:5, 9:16, 16:9, 3:4), rotate, flip
- **Watermark** — Text/image watermark with opacity, size, rotation, position
- **Speed** — 0.25x–4x with pitch preservation
- **Audio Extract** — MP3, AAC, WAV, FLAC
- **Export** — MP4, MOV, MKV, WebM with custom settings
- **Preview** — ExoPlayer playback with metadata
- **File Manager** — Recent videos, share, delete
- **Processing Queue** — Background jobs, pause/resume/cancel, progress & ETA
- **History** — Processing history with Room
- **Settings** — Dark mode, defaults, hardware acceleration

## Project Structure

```
VideoEditorPro/
├── app/              # Presentation (Compose UI, ViewModels, Navigation)
├── domain/           # Models, Repository interfaces, Use Cases
├── data/             # Repository impls, FFmpeg, Room, DataStore, Service
├── core/
│   ├── common/       # Utilities, Result types
│   └── ui/           # Shared Compose components & theme
```

## Requirements

- Android Studio Ladybug (2024.2.1) or newer
- **JDK 17 or 21** (Android Studio bundled JBR recommended — Java 26 is not yet supported by Gradle/Kotlin)
- Android SDK 35
- minSdk 26 (Android 8.0)
- targetSdk 35 (Android 15)

## Setup

1. Clone or open the project in Android Studio
2. Sync Gradle — dependencies resolve from Maven Central
3. Connect a device or start an emulator (API 26+)
4. Run the `app` configuration

```bash
./gradlew assembleDebug
```

## Permissions

- `READ_MEDIA_VIDEO` (Android 13+)
- `READ_EXTERNAL_STORAGE` (Android 12 and below)
- `POST_NOTIFICATIONS` — processing notifications
- `FOREGROUND_SERVICE` — long-running video tasks

## FFmpeg

Uses [ffmpegkit-maintained](https://github.com/ffmpegkit-maintained/ffmpeg-kit) (`dev.ffmpegkit-maintained:ffmpeg-kit-free-81:8.1.7`) with Android 15 / 16KB page size support.

For H.264/H.265 hardware encoding in production, consider upgrading to the Basic or Full GPL tier from the maintained fork.

## Output Location

Processed videos are saved to:
- App-specific: `Android/data/com.videoeditorpro/files/Movies/exports/`
- Or user-selected SAF folder when configured in settings

## License

This project is provided as a complete reference implementation. FFmpeg components are subject to LGPL/GPL licensing — review before Play Store distribution.
