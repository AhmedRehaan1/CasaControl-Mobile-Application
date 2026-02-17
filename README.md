
# Smart Home Appliances Control

https://github.com/user-attachments/assets/4883a779-0971-4df7-baaa-dea69f6a0e49


## Overview
**Smart Home Appliances Control** is an Android application designed to interact with a microcontroller-based smart home system (e.g., Arduino with HC-05 Bluetooth module). The app allows users to control home appliances like lamps and plugs remotely and monitor environmental data such as room temperature and door status in real-time.

## Features
- **Bluetooth Connectivity**: Scan for and connect to paired Bluetooth devices (specifically designed for HC-05/HC-06 modules).
- **Remote Control**:
    - **Lamp Control**: Toggle the lamp ON/OFF remotely.
    - **Plug Control**: Toggle a smart plug ON/OFF remotely.
- **Real-time Monitoring**:
    - **Door Status**: View whether the door is "Open" or "Closed".
    - **Temperature**: Monitor the current room temperature in Celsius.
- **Safety & Alerts**:
    - **Temperature Alarm**: Set a custom temperature threshold. If the room temperature exceeds this limit, the app triggers an alarm dialog.
- **Activity Logs**:
    - **Door Logs**: View a history of door opening and closing events with timestamps.

## Tech Stack
- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **UI**: XML Layouts with ViewBinding
- **Concurrency**: Kotlin Coroutines & Flow
- **Communication**: Android Bluetooth API (RFCOMM)
- **Minimum SDK**: 24 (Android 7.0 Nougat)
- **Target SDK**: 34 (Android 14)

## Project Structure
The project follows the recommended app architecture:
- **`ui`**: Contains Fragments (`DashboardFragment`, `ConnectionFragment`, `LogsFragment`) and the `MainViewModel`.
- **`data`**: Contains the `BluetoothService` for handling raw Bluetooth socket communication and the `AppRepository`.
- **`utils`**: Contains utility classes and constants (`Constants`).

## Setup & Installation
1. **Prerequisites**:
    - Android Studio Iguana or later.
    - An Android device with Bluetooth capability (Emulators do not support Bluetooth).
    - A microcontroller setup (e.g., Arduino) running the compatible firmware for the Smart Home system.

2. **Clone the Repository**:
   ```bash
   git clone <repository-url>
   ```

3. **Open in Android Studio**:
    - Open Android Studio.
    - Select **Open** and navigate to the cloned project directory.
    - Wait for Gradle sync to complete.

4. **Build and Run**:
    - Connect your Android device via USB.
    - Click the **Run** button (green play icon) in Android Studio.

## Usage Guide
1. **Connect to Device**:
    - Launch the app.
    - Grant the necessary Bluetooth permissions if prompted.
    - On the **Connection Screen**, select your smart home device from the list of paired devices.
    - Wait for the "Connected" status.

2. **Dashboard**:
    - Once connected, you will be navigated to the **Dashboard**.
    - Use the **Switches** to turn the Lamp or Plug ON/OFF.
    - Observe the **Door Status** and **Temperature** indicators.
    - Tap **Set Threshold** to define a temperature limit for alerts.

3. **View Logs**:
    - Tap the **Logs** button on the Dashboard to view the history of door activities.

## Troubleshooting
- **Connection Failed**: Ensure the microcontroller is powered on and the Bluetooth module is in range. Unpair and pair the device again in Android settings if issues persist.
- **Permissions**: The app requires `BLUETOOTH_CONNECT` and `BLUETOOTH_SCAN` permissions on Android 12+. Ensure these are granted.

## License
[Add License Here, e.g., MIT License]
