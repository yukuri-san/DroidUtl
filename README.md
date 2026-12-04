# DroidUtl

Native Android video editor aiming at AviUtl / YMM4-level editing on a phone:
multi-layer timeline, keyframe animation, PSD layer control, dialogue/subtitle
workflows and hardware-accelerated MP4 export. Built native-first (Kotlin +
C++), because a sideloaded APK can use the device fully in ways a web app cannot.

- **Repository:** https://github.com/yukuri-san/DroidUtl
- **Package:** `jp.ykr3.droidutl`
- **Version:** 0.1.0 (versionCode 1) — foundation release
- **Distribution:** APK sideloading only (not on Google Play)

## Supported environments

| Target | Detail |
|---|---|
| Android phone (baseline) | Redmi Note 11 Pro 5G — Snapdragon 695, Adreno 619, 6 GB RAM, Android 13 |
| Android generally | 64-bit only, Android 9+ (minSdk 28) |
| ChromeOS | x86_64 Android container (e.g. Celeron N4000 / 4 GB RAM Chromebook) |

- ABIs: **arm64-v8a** and **x86_64** only (no 32-bit).
- One **universal APK** — no ABI splits, so the same file installs everywhere.
- Touchscreen is **not required**; no orientation lock. The UI is designed to
  stay usable with keyboard/mouse in a resizable window.

## What v0.1 contains

- Gradle + Kotlin + Jetpack Compose project (AGP 8.5.2, Kotlin 2.0.20, SDK 34).
- Core project model (`core/`): layers, timeline items (text / image
  placeholder / colour background), keyframes with X/Y/Z, scale, rotation,
  opacity, and easing types (linear, ease-in, ease-out, ease-in-out, smooth,
  back, bounce) with interpolation.
- **Native C++ core** (`libdroidutl_core.so`, JNI): performs the easing
  evaluation the preview uses every frame, with an identical Kotlin fallback
  if the library cannot be loaded.
- Editor skeleton: Compose Canvas preview that renders items at the playhead
  using keyframe interpolation; multi-layer timeline with draggable playhead;
  play/pause; add text / add background; item selection with a property panel
  showing the interpolated transform at the current time.
- Project save/load as JSON in app-internal storage (auto-load on start).
- Stub interfaces for the future OpenGL ES renderer (`renderer/`) and
  MediaCodec exporter (`export/`).

Not yet in v0.1: real media import, PSD parsing, video export, audio.

## Roadmap

- **v0.2** — PSD import + layer control, dialogue items, subtitles, mouth
  animation (YMM4 side); MediaCodec hardware export.
- **v0.3** — Bezier easing / curve editor, camera & group control, shader
  effects, OpenGL ES preview renderer.
- Later — FFmpeg native fallback, Oboe/AAudio audio engine, text-PV and MAD
  workflows. See [DESIGN.md](DESIGN.md) for the full native-stack plan.

## Build

Requirements: JDK 17, Android SDK platform 34 + build-tools 34, NDK
26.3.11579264, CMake 3.22.1.

```sh
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./gradlew assembleDebug
# -> app/build/outputs/apk/debug/app-debug.apk
```

> Push policy: changes are explained to the owner first and pushed only
> after approval.
