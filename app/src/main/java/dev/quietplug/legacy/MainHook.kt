package dev.quietplug.legacy

import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

/**
 * QuietPlug Legacy — Android 9 Pie to 11 R Charging Animation Disabler
 * Target: Android 11 (Pure AOSP) · API 28–30
 * Compatible with: LSPosed (Riru/Zygisk) and EdXposed (API 82+)
 * Haptics: kept on by default (optional toggle)
 */
class MainHook : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        when (lpparam.packageName) {
            "com.android.systemui" -> hookSystemUi(lpparam.classLoader)
            "android" -> hookAndroidFramework(lpparam.classLoader)
            BuildConfig.APPLICATION_ID -> hookSelfStatus(lpparam.classLoader)
        }
    }

    private fun hookSystemUi(cl: ClassLoader) {
        log("Attaching Pie–11 hooks to com.android.systemui (AOSP 11, Pure AOSP)")
        // Wireless charging overlay introduced in Android 9 Pie (API 28)
        runHook("WirelessChargingAnimation") {
            val wirelessClazz = XposedHelpers.findClassIfExists(
                "com.android.systemui.charging.WirelessChargingAnimation",
                cl
            )
            if (wirelessClazz != null) {
                XposedBridge.hookAllMethods(
                    wirelessClazz,
                    "show",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            if (pref(Prefs.KEY_WIRELESS_ANIM, Prefs.DEFAULT_WIRELESS_ANIM)) {
                                log("Blocked WirelessChargingAnimation.show()")
                                param.result = null
                            }
                        }
                    }
                )
            }

            // On Android 9–11, StatusBar (not CentralSurfacesImpl) owns showWirelessChargingAnimation.
            val statusBarClazz = XposedHelpers.findClassIfExists(
                "com.android.systemui.statusbar.phone.StatusBar",
                cl
            )
            if (statusBarClazz != null) {
                XposedBridge.hookAllMethods(
                    statusBarClazz,
                    "showWirelessChargingAnimation",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            if (pref(Prefs.KEY_WIRELESS_ANIM, Prefs.DEFAULT_WIRELESS_ANIM)) {
                                log("Blocked StatusBar.showWirelessChargingAnimation")
                                param.result = null
                            }
                        }
                    }
                )
            }
        }

        // Doze / ambient pulse triggered by docking or charging (2-arg on Pie–Q, 3-arg on R)
        runHook("DozeTriggers") {
            val dozeClazz = XposedHelpers.findClassIfExists(
                "com.android.systemui.doze.DozeTriggers",
                cl
            ) ?: return@runHook

            val dozeLogClazz = XposedHelpers.findClassIfExists(
                "com.android.systemui.doze.DozeLog",
                cl
            )
            val blockedReasons = mutableSetOf<Int>()
            if (dozeLogClazz != null) {
                listOf("PULSE_REASON_DOCKING", "REASON_DOCKING").forEach { field ->
                    try {
                        blockedReasons.add(XposedHelpers.getStaticIntField(dozeLogClazz, field))
                    } catch (_: Throwable) {
                        // Field absent on this build
                    }
                }
            }

            if (blockedReasons.isNotEmpty()) {
                XposedBridge.hookAllMethods(
                    dozeClazz,
                    "requestPulse",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            val reason = param.args.getOrNull(0) as? Int ?: return
                            if (!blockedReasons.contains(reason)) return
                            if (pref(Prefs.KEY_DOZE_PULSE, Prefs.DEFAULT_DOZE_PULSE)) {
                                param.args?.firstOrNull { it is Runnable }?.let { cb ->
                                    try { (cb as Runnable).run() } catch (_: Throwable) {}
                                }
                                log("Blocked DozeTriggers.requestPulse(reason=$reason)")
                                param.result = null
                            }
                        }
                    }
                )
            }
        }

        // Suppress transient charging text flashes on Android 9–11 lockscreen
        runHook("KeyguardIndicationController") {
            listOf(
                "com.android.systemui.statusbar.KeyguardIndicationController",
                "com.android.systemui.statusbar.phone.KeyguardIndicationController"
            ).forEach { className ->
                val clazz = XposedHelpers.findClassIfExists(className, cl) ?: return@forEach
                XposedBridge.hookAllMethods(
                    clazz,
                    "showTransientIndication",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            val text = param.args.getOrNull(0)?.toString() ?: return
                            if (!text.contains("charging", ignoreCase = true) &&
                                !text.contains("charged", ignoreCase = true)
                            ) {
                                return
                            }
                            if (pref(Prefs.KEY_KEYGUARD_FLASH, Prefs.DEFAULT_KEYGUARD_FLASH)) {
                                log("Blocked KeyguardIndicationController transient charging flash")
                                param.result = null
                            }
                        }
                    }
                )
            }
        }

        // Optional charging start chime suppression (default: kept on)
        runHook("PowerUI.playSound") {
            val powerUiClazz = XposedHelpers.findClassIfExists(
                "com.android.systemui.power.PowerUI",
                cl
            ) ?: return@runHook
            XposedBridge.hookAllMethods(
                powerUiClazz,
                "playSound",
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        if (pref(Prefs.KEY_CHARGING_SOUND, Prefs.DEFAULT_CHARGING_SOUND)) {
                            log("Muted PowerUI.playSound")
                            param.result = null
                            }
                    }
                }
            )
        }

        // Optional charging haptic suppression (default: kept on)
        runHook("StatusBar.ChargingHaptics") {
            val statusBar = XposedHelpers.findClassIfExists(
                "com.android.systemui.statusbar.phone.StatusBar",
                cl
            ) ?: return@runHook
            listOf("vibrateOnCharging", "playChargingHaptic").forEach { method ->
                XposedBridge.hookAllMethods(
                    statusBar,
                    method,
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            if (pref(Prefs.KEY_CHARGING_VIBRATION, Prefs.DEFAULT_CHARGING_VIBRATION)) {
                                log("Blocked StatusBar.$method")
                                param.result = null
                            }
                        }
                    }
                )
            }
        }
    }

    private fun hookAndroidFramework(cl: ClassLoader) {
        log("Attaching wake-suppression hook to android (system_server)")
        runHook("PowerManagerService.shouldWakeUpWhenPluggedOrUnpluggedLocked") {
            val pmsClazz = XposedHelpers.findClassIfExists(
                "com.android.server.power.PowerManagerService",
                cl
            ) ?: return@runHook

            val hooked = XposedBridge.hookAllMethods(
                pmsClazz,
                "shouldWakeUpWhenPluggedOrUnpluggedLocked",
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val wasPowered = param.args.getOrNull(0) as? Boolean ?: return
                        if (!wasPowered && pref(Prefs.KEY_WAKE_ON_PLUG, Prefs.DEFAULT_WAKE_ON_PLUG)) {
                            log("Suppressed screen wake on plug-in")
                            param.result = false
                        } else if (wasPowered && pref(Prefs.KEY_WAKE_ON_UNPLUG, Prefs.DEFAULT_WAKE_ON_UNPLUG)) {
                            log("Suppressed screen wake on unplug")
                            param.result = false
                        }
                    }
                }
            )
            log("Hooked PowerManagerService (${hooked.size} overload(s))")
        }
    }

    private fun hookSelfStatus(cl: ClassLoader) {
        runHook("SettingsActivity.isModuleActive") {
            val clazz = XposedHelpers.findClassIfExists(
                "dev.quietplug.legacy.SettingsActivity",
                cl
            ) ?: return@runHook
            XposedHelpers.findAndHookMethod(
                clazz,
                "isModuleActive",
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        param.result = true
                    }
                }
            )
        }
    }

    private fun runHook(tag: String, block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            XposedBridge.log("[QuietPlug Legacy] Hook '$tag' skipped: ${t.javaClass.simpleName}: ${t.message}")
        }
    }

    private val prefs: XSharedPreferences by lazy {
        XSharedPreferences(BuildConfig.APPLICATION_ID, Prefs.NAME)
    }

    private fun pref(key: String, defaultValue: Boolean): Boolean {
        return try {
            prefs.reload()
            prefs.getBoolean(key, defaultValue)
        } catch (_: Throwable) {
            defaultValue
        }
    }

    private fun log(msg: String) {
        if (pref(Prefs.KEY_DEBUG_LOGGING, Prefs.DEFAULT_DEBUG_LOGGING)) {
            XposedBridge.log("[QuietPlug Legacy] $msg")
        }
    }
}
