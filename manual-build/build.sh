#!/usr/bin/env bash
# Manual APK build for DroidUtl v0.1 — fallback pipeline used in the Muse VM,
# where the Gradle daemon's client<->daemon socket communication does not work
# (client connects, daemon never receives the build; every Gradle invocation
# fails with "Could not receive a message from the daemon").
#
# The Gradle project in the repo root remains the canonical build for normal
# environments (Android Studio / CI):  ./gradlew assembleDebug
# This script reproduces the same APK with single-process tools only:
# aapt2 -> kotlinc (+Compose plugin) -> NDK clang -> d8 -> zipalign/apksigner.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
MB="$ROOT/manual-build"
export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/tools/jdk17}"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$HOME/android-sdk"
BT="$SDK/build-tools/34.0.0"
AJ="$SDK/platforms/android-34/android.jar"
NDK="$SDK/ndk/26.3.11579264"
KOTLINC="$HOME/workspace/tools/kotlin-2.0.20/kotlinc/bin/kotlinc"
OUT="$MB/out"
rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/dex" "$OUT/stage/lib/arm64-v8a" "$OUT/stage/lib/x86_64"

echo "== aapt2: compile + link resources, generate R =="
"$BT/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$OUT/res.zip"
# Gradle injects the package from `namespace`; aapt2 needs it in the manifest.
sed 's|<manifest xmlns:android="http://schemas.android.com/apk/res/android">|<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="jp.ykr3.droidutl">|' \
  "$ROOT/app/src/main/AndroidManifest.xml" > "$OUT/AndroidManifest.xml"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$AJ" \
  --manifest "$OUT/AndroidManifest.xml" \
  --java "$OUT/gen" --min-sdk-version 28 --target-sdk-version 34 \
  --version-code 1 --version-name "0.1.0" "$OUT/res.zip"

echo "== native: libdroidutl_core.so (arm64-v8a + x86_64) =="
TC="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin"
"$TC/aarch64-linux-android28-clang++" -shared -fPIC -O2 -std=c++17 -static-libstdc++ \
  -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/linux" \
  "$ROOT/app/src/main/cpp/droidutl_core.cpp" -o "$OUT/stage/lib/arm64-v8a/libdroidutl_core.so"
"$TC/x86_64-linux-android28-clang++" -shared -fPIC -O2 -std=c++17 -static-libstdc++ \
  -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/linux" \
  "$ROOT/app/src/main/cpp/droidutl_core.cpp" -o "$OUT/stage/lib/x86_64/libdroidutl_core.so"

echo "== kotlinc: app sources + generated R =="
# NOTE: the standalone kotlinc 2.0.20 distribution's Compose plugin is
# incompatible with its own CLI in this environment, so we run the embeddable
# compiler (the same one Gradle uses) directly, in-process.
CP="$AJ"
for j in "$MB"/libs/*.jar; do CP="$CP:$j"; done
find "$ROOT/app/src/main/java" -name '*.kt' > "$OUT/sources.txt"
find "$OUT/gen" -name '*.java' >> "$OUT/sources.txt"
"$JAVA_HOME/bin/java" \
  -cp "$MB/deps/kotlin-compiler-embeddable.jar:$MB/deps/trove4j.jar:$MB/libs/kotlin-stdlib.jar:$MB/libs/coroutines-core.jar:$MB/libs/coroutines-android.jar:$MB/libs/jetbrains-annotations.jar" \
  org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -no-stdlib -no-reflect -classpath "$CP" \
  -Xplugin="$MB/deps/compose-plugin.jar" \
  -jvm-target 17 -d "$OUT/classes.jar" @"$OUT/sources.txt"

echo "== d8: dex =="
"$BT/d8" --lib "$AJ" --min-api 28 --output "$OUT/dex" \
  "$OUT/classes.jar" "$MB"/libs/*.jar

echo "== package + align + sign =="
cp "$OUT/base.apk" "$OUT/unsigned.apk"
cp "$OUT"/dex/*.dex "$OUT/stage/"
(cd "$OUT/stage" && zip -qr "$OUT/unsigned.apk" ./*.dex lib)
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
if [ ! -f "$MB/debug.keystore" ]; then
  keytool -genkeypair -keystore "$MB/debug.keystore" -storepass android \
    -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
    -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
fi
"$BT/apksigner" sign --ks "$MB/debug.keystore" --ks-pass pass:android \
  --key-pass pass:android --out "$OUT/DroidUtl-0.1.0-debug.apk" "$OUT/aligned.apk"

mkdir -p "$ROOT/app/build/outputs/apk/debug"
cp "$OUT/DroidUtl-0.1.0-debug.apk" "$ROOT/app/build/outputs/apk/debug/app-debug.apk"
echo "APK: $OUT/DroidUtl-0.1.0-debug.apk"
"$BT/aapt" dump badging "$OUT/DroidUtl-0.1.0-debug.apk" | head -4
