# SportCam Live

Native Android app for live streaming sports with scoreboard overlay - a clone of SportCam.app

## Features
- ✅ Live camera preview
- ✅ Real-time scoreboard overlay
- ✅ Score and timer controls
- ✅ Multiple sports support (Basketball, Football, Volleyball)
- ✅ Sets tracking for Volleyball
- 🚧 YouTube/Facebook/RTMP streaming (structure ready, needs integration)

## Project Structure

```
app/
├── src/main/
│   ├── java/com/sportcam/live/
│   │   ├── MainActivity.kt          # Main activity with camera
│   │   ├── model/
│   │   │   └── SportType.kt        # Sport type enum
│   │   ├── ui/
│   │   │   ├── ScoreboardViewModel.kt
│   │   │   └── StreamSettingsDialog.kt
│   │   └── streaming/
│   │       ├── StreamManager.kt
│   │       └── model/StreamConfig.kt
│   └── res/
│       ├── layout/                 # UI layouts
│       └── values/                  # Strings, colors, themes
```

## Setup

1. Open project in Android Studio (Arctic Fox or later)
2. Sync Gradle files (File → Sync Project with Gradle Files)
3. Wait for dependencies to download
4. Connect Android device via USB (API 24+)
5. Enable USB Debugging on device
6. Run the app (Shift+F10 or click Run button)

## Permissions
- Camera (required)
- Microphone (required)
- Internet (for streaming)

## Development Notes

### Current Status
- Core UI and scoreboard functionality is complete
- Camera preview is integrated
- Score/timer controls are working
- Streaming infrastructure is in place but needs full integration with RTMP library

### Next Steps for Full Streaming
1. Complete RTMP camera integration in MainActivity
2. Test streaming to YouTube/Facebook/RTMP servers
3. Add video recording to device storage
4. Add team name editing (PRO feature)
5. Add sponsor logo overlay (PRO feature)

## Building

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK (requires signing config)
./gradlew assembleRelease
```

## Dependencies
- AndroidX Camera (for camera preview)
- RTMP library (for streaming)
- Material Components (for UI)
- Lifecycle/ViewModel (for state management)
