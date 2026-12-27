# ADB Connect WiFi

A plugin for IntelliJ-based IDEs that connects Android devices to ADB over Wi-Fi, so you can deploy and debug without keeping a USB cable plugged in.

## Features

- Set up a wireless ADB connection from a USB-connected device in one step.
- Save devices and reconnect to them later without USB.
- Connect and disconnect from a tool window that lists saved and USB devices.
- Disconnect a single saved device, or forget all of them.

## Requirements

- An IntelliJ-based IDE, such as Android Studio or IntelliJ IDEA.
- Android SDK Platform-Tools (`adb`).
- An Android device with **USB debugging** enabled.
- The computer and the device on the same network.

### How `adb` is located

The plugin looks for `platform-tools/adb` (`adb.exe` on Windows) in these SDK folders, using the first match:

1. `ANDROID_SDK_ROOT`
2. `ANDROID_HOME`
3. `~/Library/Android/sdk`
4. `~/Android/Sdk`
5. `/opt/android-sdk`
6. `~/AppData/Local/Android/Sdk`
7. `C:/Android/Sdk`

It does not search your `PATH`. If your SDK is elsewhere, set `ANDROID_HOME`.

## Installation

Build the plugin from the project root:

```bash
./gradlew buildPlugin
```

Then, in the IDE, open **Settings → Plugins → ⚙ → Install Plugin from Disk…** and select the ZIP file from `build/distributions/`.

## Usage

### First connection (USB required)

1. Connect the device by USB and accept the debugging prompt on its screen.
2. Open the plugin’s tool window.
3. Under **USB Devices**, click **Connect Wi-Fi**.
4. Unplug the cable once the success message appears.

The device is now saved.

### Reconnecting

Under **Saved Devices**, click **Connect** or **Disconnect**. Use **Refresh** to update the list.

**Forget All Devices** disconnects and removes every saved device.

The connect, disconnect and reset functions are also available as IDE actions.

## How it works

For a USB device, the plugin:

1. Runs `adb -s <serial> tcpip 5555`.
2. Reads the device’s IP address from the `wlan0` interface.
3. Runs `adb connect <ip>:5555`.
4. Saves the device name and IP address.

Saved devices are stored in `adbconnectwifi.xml` in the IDE’s configuration directory.

## Troubleshooting

| Problem | What to try |
| --- | --- |
| `ADB not found` | Install Platform-Tools and check that `ANDROID_HOME` points to your SDK. |
| `Could not detect device IP` | Turn on Wi-Fi on the device. Only the `wlan0` interface is checked. |
| Saved device no longer connects | Its IP address may have changed, or it may have rebooted. Connect by USB and set it up again. |
| Connection fails or times out | Check that both are on the same network and that it allows devices to reach each other. Each `adb` command has a 2-second timeout. |

## Security

Wireless debugging leaves the device listening on port 5555. Use it only on trusted networks. To switch back to USB mode, run `adb usb` or restart the device.
