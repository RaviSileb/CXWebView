# CXWebView

A lightweight Android WebView browser focused on privately browsing media pages with an immersive tab strip and quick system-bar hiding.

## Features

- Dark AMOLED browser UI
- Immersive tab bar that stays visible while system bars hide immediately
- Tab switching without the navigation buttons covering the content
- Rotation switch action replacing the recording button
- Screenshot capture using MediaProjection
- Screen recording support remains available in the capture layer
- Volume-key long press trigger for screenshots
- MediaStore export to Pictures/Movies

## Version

- Current release: 1.0.2
- Release tag: v1.0.2

## Build

```bash
./gradlew assembleRelease
```

## Device install

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Release artifact

The signed release APK is produced at:

```text
app/build/outputs/apk/release/app-release.apk
```

The packaged artifact is named `CXWebView-v1.0.2.apk` for release and backup distribution.
