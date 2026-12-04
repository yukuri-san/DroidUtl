package jp.ykr3.droidutl.core

/**
 * JNI bridge to libdroidutl_core.so (C++, see src/main/cpp/).
 *
 * The native core performs the per-frame easing/interpolation maths for the
 * preview. If the library cannot be loaded (unsupported ABI, corrupt APK,
 * etc.) [available] is false and callers fall back to the identical pure
 * Kotlin implementation in [EasingType] — the app never hard-depends on it.
 */
object NativeBridge {
    val available: Boolean = try {
        System.loadLibrary("droidutl_core")
        true
    } catch (e: UnsatisfiedLinkError) {
        false
    } catch (e: SecurityException) {
        false
    }

    /** Native easing evaluation; easing ordinal matches [EasingType.ordinal]. */
    external fun nativeEase(easingOrdinal: Int, t: Float): Float

    /** Native core version string, for diagnostics / About display. */
    external fun nativeCoreVersion(): String

    /** Eased fraction via native code, or null when native is unavailable. */
    fun easeOrNull(easing: EasingType, t: Float): Float? {
        if (!available) return null
        return try {
            nativeEase(easing.ordinal, t)
        } catch (e: UnsatisfiedLinkError) {
            null
        }
    }
}
