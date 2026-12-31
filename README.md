<div align="center">

<img src="app/src/main/ic_launcher-playstore.png" alt="KikaiSpec app icon" width="120" />

# KikaiSpec

**Privacy-focused Android hardware inspector, live telemetry monitor, and diagnostics tool by ZykRave.**

<p>
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.4.21" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-BOM_2026.06.01-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Material_3-Cream_Ink-D1243B?style=flat-square&logo=materialdesign&logoColor=white" alt="Material 3" />
  <img src="https://img.shields.io/badge/Android-API_26%E2%80%9337-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android API 26-37" />
  <img src="https://img.shields.io/badge/Room-2.8.5-0F9D58?style=flat-square&logo=sqlite&logoColor=white" alt="Room 2.8.5" />
  <img src="https://img.shields.io/badge/Shizuku-13.1.5-5B3DF5?style=flat-square" alt="Shizuku 13.1.5" />
  <img src="https://img.shields.io/badge/License-GPL--3.0-blue?style=flat-square" alt="License GPL-3.0" />
</p>

<p>
  <a href="https://rookieenough.github.io/Orion-Data/app/?id=kikaispec">
    <img src="https://img.shields.io/badge/Download_on-Orion_Store-D1243B?style=for-the-badge" alt="Download on Orion Store" />
  </a>
</p>

</div>

---

## What KikaiSpec Does

KikaiSpec surfaces real on-device hardware readings with explicit `AvailabilityStatus` and `MetricSource` tracking—never fabricated placeholder values.

- **Overview:** Device identity, SoC, Android/API version, customizable and reorderable live telemetry cards, animated charts, and Shizuku status indicator.
- **CPU:** Hardware ID, ABI/architecture, core count, instruction flags, live `/proc/stat` utilization delta (when accessible), per-core frequencies, and SELinux restriction disclosures.
- **RAM:** System physical RAM (`ActivityManager.MemoryInfo`) separated from KikaiSpec process memory, with a rolling history chart.
- **Battery & Thermal:** Charge level, source/status, voltage, current, calculated power, health, technology, Android 14+ cycle count, `PowerManager` thermal status & headroom, and readable thermal zones.
- **Storage:** Internal and external volumes via `StatFs` and `StorageManager` with zero broad storage permissions.
- **GPU:** Offscreen `EGL10` / `GLES20` query for renderer, vendor, version, GLSL, max texture size, extensions, and Vulkan capability detection.
- **Network:** Connection transport, capabilities, metered/VPN state, live `TrafficStats` Rx/Tx throughput graph, local interfaces/IPv4 addresses, and privacy-respecting Wi-Fi details.
- **Display:** Resolution, density, refresh rate, supported display modes, HDR capabilities, wide color gamut, and rotation.
- **Sensors:** Full sensor inventory with explicit consent before enabling live sampling and charting.
- **Cameras:** Static `CameraCharacteristics` inspection (resolutions, FPS ranges, autofocus, flash, RAW, apertures, focal lengths) with zero camera permission.
- **Apps:** Legitimately visible installed packages respecting Android 11+ `<queries>` rules (no `QUERY_ALL_PACKAGES`), with search and User/System filters.
- **Diagnostics:** Cancellable, thermally safe benchmarks for CPU, RAM, Storage (non-destructive 16 MB cache file), Sensor, Display, Camera, and Network checks.
- **Shizuku (Optional):** Read-only binder metadata via the official Shizuku API. Works completely without root or Shizuku and never executes arbitrary shell commands.
- **Live Monitoring Service:** User-initiated foreground service with a persistent notification, Stop action, configurable intervals, and local Room history (never auto-starts on boot).
- **History & CSV Export:** Local Room telemetry/benchmark storage and DataStore preferences with RFC4180 CSV export via `FileProvider`.
- **GitHub Releases Update Checker:** Lightweight startup check against `zykrave/kikaispec` releases using standard `HttpURLConnection` + `JSONObject`, showing an in-app update dialog with release notes and direct APK/release download link.
- **Cream Ink Themes:** Warm `Light`, `Dark`, `AMOLED`, and `System` modes with 6 accent presets and optional Android 12+ dynamic accent.

---

## Screenshots

<table align="center">
  <tr>
    <td align="center"><img src="App-view/KikaiSpec1.jpg" alt="KikaiSpec screenshot 1" width="260" /></td>
    <td align="center"><img src="App-view/KikaiSpec2.jpg" alt="KikaiSpec screenshot 2" width="260" /></td>
    <td align="center"><img src="App-view/KikaiSpec3.jpg" alt="KikaiSpec screenshot 3" width="260" /></td>
  </tr>
</table>

---

## Tech Stack

| Layer | Technology | Details |
|---|---|---|
| **Language** | ![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white) | Coroutines `1.10.2`, KSP `2.3.14` |
| **UI** | ![Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white) | Compose BOM `2026.06.01`, responsive `NavigationBar` / `NavigationRail` + `ModalNavigationDrawer`, bundled `Manrope` & `JetBrains Mono` |
| **Architecture** | ![Android](https://img.shields.io/badge/MVVM-StateFlow-3DDC84?style=flat-square&logo=android&logoColor=white) | `AppContainer` DI, `KikaiViewModel`, Navigation Compose `2.8.9`, Lifecycle `2.8.7` |
| **Persistence** | ![Room](https://img.shields.io/badge/Room-2.8.5-0F9D58?style=flat-square&logo=sqlite&logoColor=white) | Room local history + DataStore Preferences `1.1.7` + `FileProvider` CSV export |
| **Background & IPC** | ![Shizuku](https://img.shields.io/badge/Service-Shizuku_13.1.5-5B3DF5?style=flat-square) | Foreground `MonitoringService` (`specialUse`) + optional read-only Shizuku API `13.1.5` |
| **Networking** | ![SDK](https://img.shields.io/badge/Standard_SDK-No_Extra_Deps-607D8B?style=flat-square) | `HttpURLConnection` + `org.json.JSONObject` (GitHub Releases update check only) |
| **Build & SDK** | ![Gradle](https://img.shields.io/badge/AGP-9.1.1-02303A?style=flat-square&logo=gradle&logoColor=white) | `minSdk 26` · `targetSdk 37` · `compileSdk 37` · Java 11 bytecode |

---

## Privacy & Permissions

KikaiSpec has **no accounts, no ads, no analytics, no telemetry, and no data uploads**. The `INTERNET` permission is used **solely** to check GitHub Releases for new app versions; all hardware readings, monitoring history, and benchmark results stay on your device.

| Permission | Type | Reason |
|---|---|---|
| `INTERNET` | Normal | Check GitHub Releases for app updates only (no telemetry, analytics, or ads) |
| `ACCESS_NETWORK_STATE` | Normal | Inspect network transport and capabilities |
| `ACCESS_WIFI_STATE` | Normal | Read Wi-Fi link speed, frequency, and RSSI |
| `FOREGROUND_SERVICE` | Normal | Run the user-initiated background monitoring service |
| `FOREGROUND_SERVICE_SPECIAL_USE` | Normal (API 34+) | Declare continuous hardware telemetry foreground service type |
| `POST_NOTIFICATIONS` | Runtime (API 33+) | Show the persistent monitoring notification with Stop action (requested only when enabled) |

---

## Build & Run

1. Open the repository folder in **Android Studio** (with **Android SDK Platform 37** installed).
2. Let Gradle sync, then run on a device or emulator running **Android 8.0 (API 26)** or newer, or build from the command line:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

To sign a release build, use **Build > Generate Signed App Bundle / APK** in Android Studio, or provide `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` environment variables. Never commit signing keys to Git.

---

## License & Credits

Licensed under the **GNU General Public License v3.0 (GPL-3.0-or-later)**. See [`LICENSE`](LICENSE).

- **Author:** ZykRave (`com.zykrave.app`)
- **Open-Source Dependencies:**
  - Jetpack Compose, Material 3, Room, DataStore, Navigation, Lifecycle (Apache License 2.0)
  - Kotlin Coroutines (Apache License 2.0)
  - Shizuku API by RikkaApps (Apache License 2.0)
  - Manrope & JetBrains Mono fonts (SIL Open Font License 1.1)
