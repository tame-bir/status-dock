# Tame Status Dock

Ubuntu-inspired centered floating status dock and LSPosed/Xposed module for Android System UI (tested on Samsung Galaxy M14 5G / SM-M146B, Android 15 / One UI).

## Status
- Package: `et.tame.statusdock`
- Version: `0.1.0-m14`
- Entry hook: `et.tame.statusdock.DockModule` (via `assets/xposed_init`)
- Source layout: Recovered Java sources under `app/src/main/java/` plus manifest and resources.

## Setup (LSPosed)
1. Install the module APK and enable **Tame Status Dock** in LSPosed.
2. Tick **System UI** (`com.android.systemui`) in the module scope.
3. Reboot or restart System UI, then open the app to configure geometry, split pills, colors, bubbles, and gestures.
