package dev.quietplug.xposed

/**
 * Shared preference keys & defaults for QuietPlug.
 * Defaults match your QuietPlug configuration: screen wake and charging
 * animations blocked; charging haptics kept on.
 */
object Prefs {
    const val NAME = "quietplug_prefs"

    const val KEY_WIRED_RIPPLE = "block_wired_ripple"
    const val KEY_WIRELESS_ANIM = "block_wireless_animation"
    const val KEY_WAKE_ON_PLUG = "block_wake_on_plug"
    const val KEY_WAKE_ON_UNPLUG = "block_wake_on_unplug"
    const val KEY_DOZE_PULSE = "block_doze_pulse"
    const val KEY_CHARGING_SOUND = "block_charging_sound"
    const val KEY_CHARGING_VIBRATION = "block_charging_vibration"
    const val KEY_DEBUG_LOGGING = "debug_logging"

    const val DEFAULT_WIRED_RIPPLE = true
    const val DEFAULT_WIRELESS_ANIM = true
    const val DEFAULT_WAKE_ON_PLUG = true
    const val DEFAULT_WAKE_ON_UNPLUG = true
    const val DEFAULT_DOZE_PULSE = true
    const val DEFAULT_CHARGING_SOUND = false
    const val DEFAULT_CHARGING_VIBRATION = false
    const val DEFAULT_DEBUG_LOGGING = false
}
