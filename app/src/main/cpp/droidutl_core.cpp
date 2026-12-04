// DroidUtl native core (libdroidutl_core.so)
//
// v0.1 scope: easing evaluation used by the preview's keyframe
// interpolation, called from Kotlin via NativeBridge on every frame.
// The maths here MUST stay identical to the Kotlin fallback in
// core/Easing.kt (EasingType.applyKotlin).
//
// Planned growth (see DESIGN.md): timeline sampling, waveform peaks,
// colour conversion — hot per-frame/per-sample work belongs here.

#include <jni.h>
#include <cmath>
#include <algorithm>

namespace {

float bounce_out(float x) {
    const float n1 = 7.5625f;
    const float d1 = 2.75f;
    if (x < 1.0f / d1) {
        return n1 * x * x;
    } else if (x < 2.0f / d1) {
        float y = x - 1.5f / d1;
        return n1 * y * y + 0.75f;
    } else if (x < 2.5f / d1) {
        float y = x - 2.25f / d1;
        return n1 * y * y + 0.9375f;
    } else {
        float y = x - 2.625f / d1;
        return n1 * y * y + 0.984375f;
    }
}

// Ordinals must match jp.ykr3.droidutl.core.EasingType:
// 0 LINEAR, 1 EASE_IN, 2 EASE_OUT, 3 EASE_IN_OUT, 4 SMOOTH, 5 BACK, 6 BOUNCE
float ease(int ordinal, float t) {
    float x = std::clamp(t, 0.0f, 1.0f);
    switch (ordinal) {
        case 0:
            return x;
        case 1:
            return x * x * x;
        case 2:
            return 1.0f - std::pow(1.0f - x, 3.0f);
        case 3:
            return x < 0.5f ? 4.0f * x * x * x
                            : 1.0f - std::pow(-2.0f * x + 2.0f, 3.0f) / 2.0f;
        case 4:
            return x * x * (3.0f - 2.0f * x);
        case 5: {
            const float c1 = 1.70158f;
            const float c3 = c1 + 1.0f;
            float y = x - 1.0f;
            return 1.0f + c3 * y * y * y + c1 * y * y;
        }
        case 6:
            return bounce_out(x);
        default:
            return x;
    }
}

}  // namespace

extern "C" {

JNIEXPORT jfloat JNICALL
Java_jp_ykr3_droidutl_core_NativeBridge_nativeEase(JNIEnv* /*env*/, jobject /*thiz*/,
                                                   jint easingOrdinal, jfloat t) {
    return ease(easingOrdinal, t);
}

JNIEXPORT jstring JNICALL
Java_jp_ykr3_droidutl_core_NativeBridge_nativeCoreVersion(JNIEnv* env, jobject /*thiz*/) {
    return env->NewStringUTF("droidutl_core 0.1.0 (C++17, easing)");
}

}  // extern "C"
