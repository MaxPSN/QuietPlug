package dev.quietplug.legacy

/**
 * Shared preference keys & defaults for QuietPlug Legacy (Android 9–11).
 * Defaults: screen wake, wireless overlay, ambient pulse, and keyguard charging flash blocked;
 * charging haptics kept on by default.
 */
object Prefs {
    const val PACKAGE_NAME = "dev.quietplug.legacy"
    const val NAME = "quietplug_legacy_prefs"

    const val KEY_WIRELESS_ANIM = "block_wireless_animation"
    const val KEY_WAKE_ON_PLUG = "block_wake_on_plug"
    const val KEY_WAKE_ON_UNPLUG = "block_wake_on_unplug"
    const val KEY_DOZE_PULSE = "block_doze_pulse"
    const val KEY_KEYGUARD_FLASH = "block_keyguard_flash"
    const val KEY_CHARGING_SOUND = "block_charging_sound"
    const val KEY_CHARGING_VIBRATION = "block_charging_vibration"
    const val KEY_DEBUG_LOGGING = "debug_logging"

    const val DEFAULT_WIRELESS_ANIM = true
    const val DEFAULT_WAKE_ON_PLUG = true
    const val DEFAULT_WAKE_ON_UNPLUG = true
    const val DEFAULT_DOZE_PULSE = true
    const val DEFAULT_KEYGUARD_FLASH = true
    const val DEFAULT_CHARGING_SOUND = false
    const val DEFAULT_CHARGING_VIBRATION = false
    const val DEFAULT_DEBUG_LOGGING = false
}
