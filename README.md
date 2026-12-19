# Hello there
The Indian engineers in Google thought it's funny to add a cumming effect when you plug in a charger.
I'm putting an end to this.

Vibecoded this with Google's own AIstudio



Despite what the readme says. You can toggle all options in the setting app.

Below is the untouched stock readme

--------------------------

# QuietPlug (LSPosed Module)

Generated for **Android 15 (Pure AOSP)**.

- **Screen wake on plug/unplug:** Disabled
- **Wired charging ripple:** Disabled
- **Wireless charging overlay:** Disabled
- **Charging haptics:** Kept on (optional toggle in app)
- **Charging chime:** Kept on (optional toggle in app)

## Build the APK

### Option A — GitHub Actions (no local Android Studio required)
1. Unzip this folder and push it to a new GitHub repository.
2. Open the **Actions** tab → run **Build QuietPlug APK**.
3. Download `quietplug_no_charge_anim-debug-apk` and extract `app-debug.apk`.

### Option B — Android Studio / Local Gradle
1. Open this folder in **Android Studio** (JDK 17 + Android SDK 35).
2. Run **Build → Build APK(s)** (or `gradle assembleDebug` in terminal).
3. Install `app/build/outputs/apk/debug/app-debug.apk`.

## Activate in LSPosed
1. Open **LSPosed Manager** → **Modules** → enable **QuietPlug**.
2. Keep the pre-selected scope checked:
   - `com.android.systemui`
   - `android`
3. Reboot the device (required once so `system_server` attaches `PowerManagerService`).
4. Open **QuietPlug** from your launcher (or tap its settings icon inside LSPosed Manager) to toggle animations, screen wake, haptics, and chimes live without recompiling.

## Verify & troubleshoot
```bash
adb logcat -s LSPosed-Bridge | grep "QuietPlug"
```
If a hook logs `skipped`, your ROM renamed the class or method. Turn on **Debug logging** inside the app and check LSPosed logs.
