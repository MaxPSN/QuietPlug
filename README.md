# QuietPlug Legacy (Android 9 Pie – 11 R)

Separate legacy edition tailored for **Android 9 (API 28)**, **Android 10 (API 29)**, and **Android 11 (API 30)**.

- **Screen wake on plug/unplug:** Disabled
- **Wireless charging overlay:** Disabled
- **Doze / ambient plug pulse:** Disabled
- **Keyguard charging text flash:** Disabled
- **Charging haptics:** Kept on (optional toggle in app)
- **Charging chime:** Kept on (optional toggle in app)
- **Android 12+ wired ripple:** Not included (does not exist on Pie–11)

## Framework Compatibility
- **LSPosed (Riru or Zygisk):** Full support including live in-app toggles (`xposedsharedprefs=true`).
- **EdXposed (Android 9 Pie / 10 Q):** Hooks work via `xposedminversion=82`; older EdXposed builds that ignore `xposedsharedprefs` automatically fall back to your compiled defaults.

## Build the APK
### Option A — GitHub Actions (recommended, no Android Studio needed)
1. Unzip and push this folder to a GitHub repository.
2. Open **Actions** → **Build QuietPlug Legacy APK**.
3. Download `quietplug_legacy_pie_r-debug-apk` and extract `app-debug.apk`.

### Option B — Android Studio / Gradle CLI
1. Open this folder in **Android Studio** (JDK 17 + Android SDK 30).
2. Run `gradle assembleDebug` (or **Build → Build APK(s)**).

## Activate
1. Install `app-debug.apk`.
2. Enable **QuietPlug Legacy** in **LSPosed** (or **EdXposed**).
3. Tick both scopes:
   - `com.android.systemui`
   - `android`
4. Reboot once so `system_server` attaches `PowerManagerService`.

## Verify
```bash
adb logcat | grep "QuietPlug Legacy"
```
