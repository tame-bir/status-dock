# Tame Status Dock

An Ubuntu-inspired floating status dock for Android, powered by LSPosed.

Tame Status Dock transforms the Android status bar into a customizable floating dock, with a centered layout and flexible visual settings.

## Screenshots

<p align="center">
  <a href="screenshots/app-customization.jpg"><img src="screenshots/app-customization.jpg" alt="Status Dock customization screen" width="240"></a>
  <a href="screenshots/lock-screen.jpg"><img src="screenshots/lock-screen.jpg" alt="Status Dock on the lock screen" width="240"></a>
  <a href="screenshots/notification-alignment.png"><img src="screenshots/notification-alignment.png" alt="Notification icons aligned inside the dock" width="240"></a>
  <a href="screenshots/home-screen.jpg"><img src="screenshots/home-screen.jpg" alt="Status Dock on the home screen" width="240"></a>
  <a href="screenshots/smart-settings.jpg"><img src="screenshots/smart-settings.jpg" alt="Status Dock smart settings and gestures" width="240"></a>
  <a href="screenshots/split-dock.jpg"><img src="screenshots/split-dock.jpg" alt="Split status dock on the home screen" width="240"></a>
</p>

## Features

- Centered floating status dock.
- Customizable dock geometry and positioning.
- Split-pill layouts.
- Custom colors and opacity.
- Customizable bubble appearance.
- Gesture support.
- Portrait and landscape orientation support.
- Live settings application after initial activation.
- Adaptive background behavior based on System UI status icon appearance.
- Optional hiding of carrier names on the lock screen.

## Compatibility

- Android 12 or newer.
- LSPosed / Xposed framework.
- Tested on Samsung Galaxy M14 5G (SM-M146B).
- Tested with Android 15 / One UI.

Compatibility with other devices and Android interfaces has not yet been established.

## Installation

1. Install the Tame Status Dock APK.
2. Enable the module in LSPosed.
3. Select **System UI** in the module scope.
4. Restart System UI or reboot your device.
5. Open Tame Status Dock and configure your preferences.
6. Use **Apply to status bar** to apply subsequent settings.

## Configuration

The application provides customization options for:

- Dock dimensions and position.
- Split-pill layout.
- Background color and opacity.
- Bubble appearance.
- Gesture behavior.
- Orientation behavior.

Available options may depend on your device and System UI implementation.

## Building

### Requirements

- JDK 17 or newer.
- Android SDK Platform 35.
- Android SDK Build Tools.
- Git.

### Clone the repository

```bash
git clone https://github.com/tame-bir/status-dock.git
cd status-dock
