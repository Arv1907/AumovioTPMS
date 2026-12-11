# 4W TPMS Android Demo

A native Java Android app showing **FL (front left)** and **RR (rear right)** tire pressure and temperature, a tire filling assistant, and low/high pressure alerts.

## Included
- Vehicle-style two-tire dashboard
- FL/RR pressure in PSI and temperature in °C
- Low pressure <28 PSI and high pressure >38 PSI demo notifications
- Tire filling assistant to demo target 33 PSI
- Settings tab: editable low-pressure threshold, high-pressure threshold and filling target, saved persistently on device
- Simulated sensor sliders for testing
- GitHub Actions workflow to generate a debug APK

## Build using GitHub (no local Android Studio)
1. Create a new GitHub repository.
2. Upload the **contents of this folder** to the repository root, including `.github/workflows/build-apk.yml`.
3. Open **Actions** > **Build Android APK** > **Run workflow** (or push to `main`).
4. After success, download artifact **TPMS4W-debug-apk** and install `app-debug.apk` on an Android device.

## Android Studio
Open the folder as a Gradle project, sync, then Build > Build APK(s). Uses JDK 17, Android Gradle Plugin 8.7.3, Gradle 8.9 and compileSdk 35.

## Important
**This is a simulated demo, not a real sensor integration.** BLE reception requires your sensor's advertisement/GATT payload format, device identification and decoding specification. Temperature values are static demo values. Thresholds (28/38 PSI) and filling target (33 PSI) are illustrative, **not vehicle specifications**. Set these using the OEM tire placard, including load and cold-tire conditions, before real use. Alerts are generated when simulated readings cross into an abnormal state while the app is running; continuous background monitoring is not implemented. Do not rely on this prototype for vehicle safety.
