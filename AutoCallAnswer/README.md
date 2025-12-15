# Auto Call Answer - Android App

An Android application that automatically answers incoming phone calls with a simple toggle switch.

## Features

- **Auto-Answer Toggle**: Simple on/off switch to enable or disable auto-answering
- **Background Service**: Runs reliably in the background to detect incoming calls
- **Boot Persistence**: Automatically starts on device boot if enabled
- **Modern UI**: Clean, dark-themed interface with status indicators
- **Permission Handling**: Graceful permission requests with explanations

## Requirements

- Android 8.0 (API 26) or higher
- Phone permissions must be granted

## How to Build

### Using Android Studio

1. Open Android Studio
2. Select "Open an existing project"
3. Navigate to the `AutoCallAnswer` folder and select it
4. Wait for Gradle sync to complete
5. Click "Run" or press `Shift+F10` to build and install

### Using Command Line

```bash
cd AutoCallAnswer
./gradlew assembleDebug
```

The APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

## Installation

1. Build the APK using one of the methods above
2. Transfer the APK to your Android device
3. Enable "Install from unknown sources" in your device settings
4. Install the APK
5. Open the app and grant required permissions

## Permissions Required

- **READ_PHONE_STATE**: To detect incoming calls
- **ANSWER_PHONE_CALLS**: To automatically answer calls (Android 8.0+)
- **CALL_PHONE**: For legacy call handling
- **RECEIVE_BOOT_COMPLETED**: To start on device boot
- **FOREGROUND_SERVICE**: To run the background service
- **POST_NOTIFICATIONS**: To show service notification

## Usage

1. Open the "Auto Call Answer" app
2. Grant all requested permissions when prompted
3. Toggle the switch to enable auto-answer
4. The app will now automatically answer all incoming calls
5. Toggle off to disable

## Important Notes

- **Battery Optimization**: Some devices may kill background services aggressively. You may need to disable battery optimization for this app in your device settings.
- **Manufacturer Restrictions**: Some phone manufacturers (Xiaomi, Huawei, Samsung, etc.) have additional background app restrictions. Check your device's settings to ensure the app can run in the background.
- **Do Not Disturb**: The app respects the system's Do Not Disturb settings.

## Troubleshooting

### App doesn't answer calls
1. Check that all permissions are granted
2. Disable battery optimization for the app
3. Add the app to any "auto-start" or "background app" whitelist on your device
4. Make sure the toggle is turned ON

### App closes in background
1. Go to your phone's Settings > Apps > Auto Call Answer
2. Look for "Battery" or "Battery optimization" settings
3. Set to "Don't optimize" or "Unrestricted"

## Project Structure

```
AutoCallAnswer/
├── app/
│   ├── src/main/
│   │   ├── java/com/autocall/answer/
│   │   │   ├── MainActivity.kt          # Main UI with toggle
│   │   │   ├── receiver/
│   │   │   │   ├── CallReceiver.kt       # Detects incoming calls
│   │   │   │   └── BootReceiver.kt       # Handles device boot
│   │   │   ├── service/
│   │   │   │   └── CallAnswerService.kt  # Background service
│   │   │   └── util/
│   │   │       └── PreferenceManager.kt  # Settings storage
│   │   ├── res/
│   │   │   ├── layout/                   # XML layouts
│   │   │   ├── values/                   # Colors, strings, themes
│   │   │   ├── drawable/                 # Vector icons
│   │   │   └── mipmap-*/                 # App icons
│   │   └── AndroidManifest.xml           # App configuration
│   └── build.gradle.kts                  # App build config
├── build.gradle.kts                      # Project build config
├── settings.gradle.kts                   # Gradle settings
└── README.md                             # This file
```

## License

This project is provided as-is for educational and personal use.

## Support

If you encounter any issues, please check the troubleshooting section above. For device-specific issues, search for your device model's background app restrictions settings.

