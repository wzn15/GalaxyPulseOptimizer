# GalaxyPulse Optimizer

A Kotlin + Jetpack Compose + Material 3 Samsung optimization APK (**v1.1.0**) with selectable **Shizuku** (rootless ADB shell) and **Root** (`libsu`) backends, **126 unique real optimization tools**, **One-Tap Profiles**, **Refresh Rate Lock**, **GPU/HWUI Renderer Switcher**, **JSON Backup Snapshots**, **Batch Samsung Debloat Presets**, **4 Quick Settings Tiles**, a **Floating Performance HUD**, and a multi-engine **Theme Studio** (**Material 3**, **Material You**, **Animated Frosted Glass / Glassmorphism**, **AMOLED Pure**, **One UI Ocean**, **Cyber Pulse**).

## What's New in v1.1.0

- **One-Tap Optimization Profiles**: `Gaming Mode`, `Battery Extreme`, `Daily Balanced`, `Privacy Hardened`, and `Overnight Charge Guard`.
- **Dedicated Refresh Rate Lock**: Quick bar on **Home** + full card in **Settings** (`Adaptive`, `120 Hz`, `96 Hz`, `60 Hz`, `48 Hz`) with live property readout.
- **Backup & Restore Snapshots (JSON)**: Save 24 key system/One UI settings, renderer prop, and disabled packages; restore in 1 tap or copy/import JSON.
- **Safe Samsung Debloat Presets**: Curated `Safe`, `Moderate`, and `Aggressive` checklists (26 packages) with batch **Freeze** and **Restore All**.
- **Per-App Speed & Game Booster**: Inside **Apps**, run ART `speed` / `speed-profile` compilation, override **Game Driver / ANGLE (Vulkan)**, toggle `RUN_ANY_IN_BACKGROUND` (AppOps), and set Android Standby Buckets.
- **4 Android Quick Settings Tiles**: `Smart Boost`, `120 Hz Lock`, `Deep Doze`, and `AdGuard DNS` — ready to add in Samsung's Quick Panel.
- **Live Telemetry Sparklines**: Real-time scrolling `RAM %`, `Battery Temp (°C)`, and `Battery Current (mA)` charts on the Home dashboard.
- **Floating Performance HUD Overlay**: Optional draggable overlay pill showing live `Hz`, `RAM %`, `Temp (°C)`, and `mA` over games and apps.
- **Upgraded Theme Studio + EN/DE Language Switch**: Animated ambient aurora orbs and optional **custom wallpaper image** behind **Frosted Glass**, plus instant **English / Deutsch** UI switching.
- **Optimized Release Build + Fixed GitHub Actions CI**: Minified R8/ProGuard release APK built automatically alongside the debug APK on every push.

## 126 Tools Across 8 Categories

- **RAM & Memory (16)** — Kill cached apps, trim signals, RAM Plus 0/2/4/8 GB, cached apps freezer, `drop_caches` *(Root)*, swappiness *(Root)*, inspectors.
- **Storage & Cache (16)** — `pm trim-caches`, thumbnails, empty folders, temp files, ART `bg-dexopt-job`, `speed-profile`/`speed` compile, SystemUI/Launcher AOT, `sm fstrim`, large file & stale APK scanners, crash/ANR cleanup *(Root)*.
- **Samsung One UI (18)** — 0x/0.5x/1x animations, 60/96/120 Hz, Enhanced Processing, Protect Battery, fast/super-fast charging, blur/transparency reduction, Edge Panel, game driver, AOD, lift-to-wake, CSC/Knox inspector.
- **Battery & Doze (16)** — Force/exit deep Doze, aggressive Doze timings, Adaptive Battery, App Standby, Wi-Fi/BLE/Nearby scans, mobile data always-on, batterystats reset, health/cycle/wakelock/thermal inspectors.
- **Debloater & Apps (16)** — Reversible toggles for Bixby, Samsung Free, AR Zone/Emoji, Tips, Global Goals, Kids, Facebook stubs, Customization Service, OneDrive, Gaming Hub.
- **Network & DNS (12)** — AdGuard, Cloudflare 1.1.1.1, Quad9, Auto Private DNS, Wi-Fi throttling/suspend/wakeup/logging, ping tests, IP/DNS inspector, TCP BBR *(Root)*.
- **Display, Audio & Renderer (17)** — 440/480 DPI & reset, font scale, AMOLED dark mode, timeouts, sounds/haptics, absolute BT volume, safe volume bypass, plus **SkiaVK / SkiaGL / OpenGL / Reset / GPU Pipeline Inspect**.
- **System & Kernel (15)** — Logcat clear/resize, `sync`, CPU governors *(Root)*, VM dirty ratio *(Root)*, VFS cache pressure *(Root)*, UFS read-ahead *(Root)*, SystemUI restart *(Root)*, RenderEngine `skiavkthreaded` *(Root)*, health dump.

## Build From Source

```bash
gradle :app:assembleDebug :app:assembleRelease --no-daemon
```

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Minified Release APK: `app/build/outputs/apk/release/app-release.apk`
