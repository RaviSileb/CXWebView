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

- Current release: 1.0.3
- Release tag: v1.0.3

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

The packaged artifact is named `CXWebView-v1.0.3.apk` for release and backup distribution.

---

## Technické informace

_Doplněno při auditu dokumentace 2026-12-14 (automaticky ověřeno ze stromu repozitáře, jazyků a workflow). Původní text výše zůstal zachován._

- **Repozitář:** [RaviSileb/CXWebView](https://github.com/RaviSileb/CXWebView) · viditelnost PUBLIC · poslední push 2026-12-09
- **Jazyky:** Kotlin 22655 B
- **Velikost:** 21 souborů · 3 commitů (včetně datových snapshotů, pokud jde o datový repo)
- **CI:** žádný GitHub Actions workflow v repu

### Struktura

```text
.gitignore
README.md
app
build.gradle.kts
gradle.properties
gradlew
settings.gradle.kts
```

### Build a spuštění

```bash
./gradlew assembleDebug   # debug APK (případně modul dle struktury repa)
./gradlew testDebugUnitTest
```
Instalace na zařízení: `adb install -r app/build/outputs/apk/debug/app-debug.apk` (cestu ověř podle modulu).

### Testy

V repu je 2 testovacích souborů. Spuštění: `./gradlew testDebugUnitTest` (unit) a dle potřeby `connectedDebugAndroidTest`.

### Konfigurace a bezpečnost

Tajné hodnoty (API klíče, hesla, signing) nikdy nepatří do gitu — používej proměnné prostředí, `.env` mimo repo (vzor `.env.example`, pokud existuje), GitHub Secrets v CI a na Androidu Android Keystore. Konkrétní proměnné hledej v konfiguračních souborech repa.

### Související repozitáře

Přehled všech repozitářů účtů IvarBeIis a RaviSileb, srovnání vývoje a kuchařka: [RaviSileb/seznam_repo](https://github.com/RaviSileb/seznam_repo).
