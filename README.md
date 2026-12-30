# GalaxyPulse Optimizer

A Kotlin + Jetpack Compose + Material 3 Samsung optimization APK with selectable **Shizuku** (rootless ADB shell) and **Root** (`libsu`) backends, a **GPU/HWUI Renderer Switcher**, a multi-engine **Theme Studio** (**Material 3**, **Material You**, **Frosted Glass / Glassmorphism**, **AMOLED Pure**, **One UI Ocean**, **Cyber Pulse**), and **126 unique real optimization, cleaning, debloating, and diagnostic tools**.

## Highlights

- **Selectable Privilege Engine**:
  - **Auto**: Prefers Root (`su`) when granted, otherwise falls back to Shizuku.
  - **Shizuku**: Runs commands through an official `Shizuku.UserService` (`IShellService.aidl`) — no root required.
  - **Root**: Uses `topjohnwu/libsu` (`6.0.0`) for full `su` access including kernel/sysfs tweaks.
  - **Read-only**: View device metrics, inspect info tools, and browse the catalog safely.
- **Theme Studio (in dedicated Settings tab)**:
  - **Material 3** tonal surfaces
  - **Material You** true dynamic wallpaper colors (Android 12+ with fallback)
  - **Frosted Glass** translucent glassmorphism cards over an ambient blurred orb backdrop, with adjustable **Glass Tint Opacity** slider
  - **AMOLED Pure** (`#000000` true black for Samsung OLED panels)
  - **One UI Ocean** (cobalt & cyan palette)
  - **Cyber Pulse** (electric violet & cyan palette)
  - **Light / Dark / System** color modes + **6 Accent Color Presets**
- **GPU / HWUI Renderer Switcher**:
  - Switch `debug.hwui.renderer` between **SkiaVK (Vulkan)**, **SkiaGL (OpenGL)**, **Legacy OpenGL**, and **System Default**, plus live renderer property inspection and `debug.renderengine.backend` (`skiavkthreaded` — Root).
- **126 Unique Tools Across 8 Categories**:
  - **RAM & Memory (16)** — Kill cached background apps, trim signals, RAM Plus 0/2/4/8 GB, cached apps freezer, `drop_caches` (Root), swappiness (Root), live `/proc/meminfo` & `dumpsys meminfo`.
  - **Storage & Cache (16)** — `pm trim-caches`, thumbnails, empty folders, temp files, ART `bg-dexopt-job`, `speed-profile` / `speed` compile, SystemUI/Launcher AOT compile, `sm fstrim`, large file & stale APK scanners, crash/ANR log cleanup (Root).
  - **Samsung One UI (18)** — 0x/0.5x/1x animations, 60Hz/96Hz/120Hz refresh rate, Enhanced Processing, Protect Battery, fast/super-fast charging toggles, blur/transparency reduction, Edge Panel, game driver mode, AOD, lift-to-wake, CSC/Knox/One UI inspector.
  - **Battery & Doze (16)** — Force/exit deep Doze, aggressive Doze timings, Adaptive Battery, App Standby, Wi-Fi/BLE/Nearby scan drain, mobile data always-on, diagnostic uploads, batterystats reset, battery health/cycle/wakelock/thermal inspectors.
  - **Debloater & Apps (16)** — Reversible disable/re-enable presets for Bixby, Samsung Free, AR Zone/Emoji, Tips, Global Goals, Kids, Facebook stubs, Customization Service, OneDrive, Gaming Hub, plus package inspectors.
  - **Network & DNS (12)** — Private DNS presets (AdGuard, Cloudflare 1.1.1.1, Quad9, Auto), Wi-Fi throttling, suspend optimizations, auto-wakeup, verbose logging, ping tests (1.1.1.1 / 8.8.8.8), IP/DNS inspector, TCP BBR (Root).
  - **Display, Audio & Renderer (17)** — 440/480 DPI presets, instant resolution/DPI reset, font scale, AMOLED dark mode, screen timeout presets, touch sound/haptics, absolute BT volume, safe media volume warning bypass, plus **SkiaVK / SkiaGL / OpenGL / Reset / GPU Pipeline Inspect**.
  - **System & Kernel (15)** — Logcat clear/resize, `sync`, CPU governors (`performance`/`schedutil`/`powersave` — Root), VM dirty ratio (Root), VFS cache pressure (Root), UFS read-ahead (Root), SystemUI restart (Root), RenderEngine `skiavkthreaded` (Root), CPU/SELinux/UID/full health dump.
- **Interactive App Manager**: Search & filter installed User / Samsung / System / Disabled apps, Force Stop, Clear Cache, Freeze/Re-enable, and set Android Standby Buckets.
- **Dedicated Cleaner Studio**: Batch-select RAM & Storage cleaning actions with a Samsung RAM Plus quick switcher.
- **Console & Logs (sub-tab in Settings)**: Custom shell runner, full timestamped execution audit log (with copy/clear), command preview toggle, and confirmation prompt for Advanced actions.

## Build From Source

```bash
gradle :app:assembleDebug --no-daemon
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`

## Setup on Your Samsung Device

1. Install the debug APK (allow installing from unknown sources if prompted).
2. **Without Root (Shizuku)**: Install & start Shizuku via Wireless Debugging (or ADB), then tap **Authorize Shizuku** inside GalaxyPulse Optimizer.
3. **With Root (Magisk / KernelSU / APatch)**: Select **Root** (or **Auto**) and tap **Grant Root**.
4. Kernel/sysfs tweaks (`drop_caches`, `swappiness`, CPU governor, VM/UFS sysfs, TCP BBR, RenderEngine backend, crash dumps, SystemUI restart) are clearly badged **Root Only**.
