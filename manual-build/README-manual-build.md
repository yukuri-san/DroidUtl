# Manual build (VM fallback)

`build.sh` in this directory reproduces the debug APK without Gradle.
It was used for the v0.1 build in the Muse VM because Gradle's
client<->daemon socket communication fails in that sandbox
("Could not receive a message from the daemon" on every invocation,
daemon never receives the build despite the client connecting).

Pipeline: aapt2 (resources/R) -> NDK clang++ (libdroidutl_core.so for
arm64-v8a + x86_64, -static-libstdc++) -> embeddable Kotlin 2.0.20 compiler
run in-process with the Compose plugin -> d8 -> zipalign -> apksigner
(debug keystore in this directory, local only).

Output: out/DroidUtl-0.1.0-debug.apk, also copied to
app/build/outputs/apk/debug/app-debug.apk (the usual Gradle location).

Caveats vs. a Gradle build: library AAR manifests/resources are not merged
(only classes.jar of each AAR is dexed); the app's own resources are linked.
Verified with aapt: package jp.ykr3.droidutl, versionCode 1 / 0.1.0,
minSdk 28, targetSdk 34, touchscreen not required, both .so ABIs present.
Not yet run on a real device.
