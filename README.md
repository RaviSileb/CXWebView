# CXWebView

A lightweight Android WebView browser focused on XVideos-style media playback with screenshot and screen-recording capture layers.

## Features

- Dark AMOLED browser UI
- WebView fullscreen handing for inline video and pop-up suppression
- Screenshot capture using MediaProjection
- Screen recording using MediaRecorder
- Volume-key long press trigger
- MediaStore export to Pictures/Movies

## Build

```bash
./gradlew assembleRelease
```

## Device install

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```
