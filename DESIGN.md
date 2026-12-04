# DroidUtl — Design

Home: https://github.com/yukuri-san/DroidUtl · Package: `jp.ykr3.droidutl`

## Goal

Reproduce, on Android, the editing capability of AviUtl (extended timeline
editing) and YMM4 (dialogue-driven character video production): text-PV and
MAD-grade workflows, PSD layer control, keyframed animation with rich easing,
effects, and MP4 export. Long-term goal; each release is a working step.

## Targets

- **Baseline device:** Redmi Note 11 Pro 5G (Snapdragon 695 / Adreno 619 /
  6 GB RAM / Android 13). If it runs well here, it runs anywhere in scope.
- **Also supported:** ChromeOS x86_64 Android container (user's Chromebook:
  Celeron N4000 / 4 GB RAM). Manifest therefore does NOT require a
  touchscreen, does NOT lock orientation, activity is resizeable, and the UI
  must work with keyboard/mouse in freeform windows and non-phone aspect
  ratios. minSdk 28.
- **ABIs: arm64-v8a + x86_64 only.** 32-bit (armeabi-v7a, x86) was explicitly
  dropped by the owner.
- **Distribution:** one universal sideload APK (ABI splits disabled in
  `app/build.gradle.kts`). Same signing key forever; versionCode increases
  per release, or sideload updates break.

## Architecture (v0.1)

```
jp.ykr3.droidutl
├─ core/      Project model — the long-term core. Pure Kotlin, no Android deps
│             except org.json: Project, Layer, TimelineItem, Keyframe,
│             TransformState (X/Y/Z, scale, rotation, opacity),
│             EasingType (7 types), ProjectJson, NativeBridge (JNI)
├─ cpp/       libdroidutl_core.so — C++17 via CMake/NDK
├─ renderer/  FrameRenderer interface + DrawCommand frame model
│             ├─ ComposeFrameRenderer (v0.1, used by the editor)
│             └─ GlFrameRenderer (stub, planned)
├─ export/    VideoExporter interface; MediaCodecExporter (stub, planned)
├─ storage/   ProjectStorage — JSON in app-internal storage
└─ ui/        Compose editor: PreviewView (Canvas), TimelineView, EditorScreen
```

Coordinates: project pixels, centre-origin, like AviUtl. Keyframe times are
relative to the owning item's start. Layer list is top-first (index 0 drawn
last/on top).

### Native-first policy (owner's explicit direction)

Performance-critical work goes native (C/C++ via NDK/JNI), not Kotlin-only.
v0.1 proof: `libdroidutl_core.so` evaluates all easing curves; the preview's
interpolation calls it every frame through `NativeBridge`, with an identical
Kotlin fallback if loading fails.

Planned native stack, per subsystem:

| Subsystem | Native choice | Why |
|---|---|---|
| Preview rendering | OpenGL ES 3 (later Vulkan) | GPU compositing + shader effects (blur/glow/colour) on Adreno 619; Canvas cannot preview complex stacks in real time |
| Video encode/decode | MediaCodec (HW) + FFmpeg native as fallback | HW codec is fast/low-power; FFmpeg covers formats/filters MediaCodec lacks (planned, NOT in v0.1) |
| Audio | Oboe / AAudio | Low-latency playback & mixing for dialogue/BGM/SE; offline mix for export |
| PSD / image decode | Native parser (zlib/libpng-class) | PSD files are large; streaming native parse avoids JVM memory pressure on 6 GB devices |
| Timeline maths | C++ core (`libdroidutl_core`) | Easing/interpolation today; waveform peaks, colour conversion, frame sampling later |

Honest costs of going native-heavy:

- **APK size grows per ABI** — every .so ships twice (arm64-v8a + x86_64) in
  the universal APK. FFmpeg alone will add tens of MB ×2.
- **Native crashes are harder** — a segfault kills the process with no Kotlin
  stack trace; keep JNI surfaces small and validate inputs on the Kotlin side.
- **Every native dependency needs both-ABI builds** — no arm-only prebuilts.
  If a library cannot be built for x86_64, it cannot be adopted.
- Toolchain weight: NDK + CMake are required to build at all.

## Roadmap

- **v0.1 (this)** — Foundation: model + native easing core, Compose preview,
  timeline/playhead, JSON persistence, renderer/export interfaces.
- **v0.2** — PSD import & per-layer control, character/dialogue items,
  subtitles, mouth open/close animation (YMM4 side). MediaCodec HW export
  (GL compositor → encoder Surface, foreground service, progress notification).
- **v0.3** — Bezier easing + curve editor, intermediate points UI, camera
  control & group control, shader effects; OpenGL ES preview replaces Canvas.
- **Later** — FFmpeg fallback export, Oboe audio engine + waveform, proxy
  media for smooth preview on mid-range SoCs, text-PV/MAD tooling.

## Build environment (this machine)

- JDK: Temurin 17.0.21 at `~/workspace/tools/jdk17`
- Gradle 8.7 (wrapper), AGP 8.5.2, Kotlin 2.0.20
- Android SDK at `~/android-sdk`: platform 34, build-tools 34.0.0,
  NDK 26.3.11579264, CMake 3.22.1
