# 5G NR Only — Pure 5G Standalone Force Tool for Android

A modern, high-contrast **Material 3 Light Theme** Android application designed to force cellular connectivity exclusively into **NR Only (5G Standalone)** mode. In weak, fluctuating, or mixed-signal environments, Android typically degrades to 4G LTE; this app prevents downgrading and locks high-throughput 5G connectivity.

---

## 🌟 Key Features

### 1. Dual-Engine Network Switching
- **Universal Mode (Zero Setup / No Root / No ADB)**:
  - Bypasses vendor dialer restrictions (`*#*#4636#*#*` often blocked on Samsung, Xiaomi, and ColorOS/Oppo).
  - Directly launches Android's hidden engineering `RadioInfo` menu.
  - Built-in visual 3-step guide showing how to select `NR only` in 5 seconds.
- **Automated 1-Tap Mode (Shizuku / Root)**:
  - Grants seamless programmatic network type switching without leaving the app.
  - Leverages Android 11+ `cmd phone set-allowed-network-types user <subId> <bitmask>` via Shizuku IPC binder.
  - Includes a **Quick Settings (QS) Tile** in your notification shade for instant 1-tap toggling.

### 2. Live 5G RF Diagnostics & Metrics
- **5G SA vs. NSA Detection**: Instantly identifies whether your connection is true Standalone (SA) or Non-Standalone (NSA) using `TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_ADVANCED`.
- **Signal Gauges**: Real-time NR-RSRP (dBm), NR-SINR (Signal-to-Noise Ratio), and NR-RSRQ (Quality).
- **Cell Tower & Band Information**:
  - Live ARFCN frequency channel lookup.
  - NR Band calculation (e.g. Band **n78** 3.5 GHz C-Band, Band **n28** 700 MHz Low-Band, Band **n41**, mmWave).
  - Physical Cell ID (PCI) and Tracking Area Code (TAC).

### 3. Dual SIM Support
- Seamlessly toggle between SIM 1 and SIM 2 slots on dual-SIM devices.

### 4. Pure Material 3 Non-Dark Light Theme
- Strict daytime readability with crisp off-white backgrounds, Royal Indigo primary accents, and vibrant Emerald status badges.
- `forceDarkAllowed = false` to guarantee an elegant, non-dark experience regardless of system dark-mode toggles.

### 5. Network Safety & Recovery
- Upfront disclaimers explaining **5G SA vs NSA** requirements.
- **"Lock 5G + 4G (NR/LTE)"** safe fallback for carriers with NSA-only networks.
- 1-tap **"Restore Default Auto Switching"** panic button.

---

## ⚠️ Important Carrier Notice (Must Read)

1. **5G Standalone (SA) Requirement**:
   - Forcing **"NR Only"** requires your carrier to have **5G Standalone (SA)** deployed (e.g., Reliance Jio in India, T-Mobile SA in the US).
   - If your carrier uses **5G NSA (Non-Standalone)** (e.g., Airtel in many regions of India), the 5G carrier wave requires a 4G LTE anchor. Forcing "NR Only" will result in **"No Service"**. In this case, use the app's **"Lock 5G + 4G (NR/LTE)"** option instead.
2. **Voice Calls & VoNR**:
   - In "NR Only" mode, voice calls require carrier **VoNR (Voice over New Radio)** or active Wi-Fi Calling (VoWiFi). If your carrier doesn't provision VoNR, voice calls won't ring while locked to NR Only.

---

## 🛠️ Build & Installation

### Requirements
- Android SDK 35 (Android 15) installed
- JDK 17 or JDK 21
- Android device running Android 8.0+ (API 26 to API 35)

### Build Debug APK via Terminal
> Note: `gradle/wrapper/gradle-wrapper.jar` is not committed. Open the project in Android Studio, or run `gradle wrapper` locally with Gradle 8.9 before using `gradlew`.

```powershell
# From the repository root
.\gradlew.bat assembleDebug
```
The compiled APK will be generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

### Install onto Device via ADB
```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 📱 How to Use

1. **Launch App**: Grant `Phone` and `Location` permissions when prompted (required by Android to read cellular signal metrics and cell towers).
2. **Select SIM Card**: Tap your active SIM slot if using Dual SIM.
3. **Choose Switching Mode**:
   - **Method A (No Setup)**: Tap **"Open Universal Engineering Menu"** -> follow the 3-step prompt -> select **"NR only"** from the dropdown.
   - **Method B (Automated 1-Tap)**: Launch [Shizuku](https://shizuku.rikka.app/) -> authorize 5G NR Only -> tap **"Force 5G (NR Only)"** directly!

---

## License

Released under the [MIT License](LICENSE).
