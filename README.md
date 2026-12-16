# Reliable Timer Scheduling Engine

A production-quality Android app demonstrating reliable background scheduling, state management, and system design under real-world constraints.

## Key Highlights

- Deterministic timer scheduling using AlarmManager with persistent storage (no in-memory timers)
- Timers survive process death and device reboot via system reconciliation
- Database-backed source of truth (Room) instead of in-memory timers
- Centralized TimerEngine to decouple UI and scheduling logic
- Explicit state machine: SCHEDULED → FIRED → CANCELLED
- Reconciliation mechanism to restore timers based on system time
- Ensured correct timer execution across system boundaries by propagating timer identity through PendingIntent

## System Design Overview

### Architecture
> TimerEngine acts as the single entry point for all scheduling operations.
```
UI (Compose)
↓
ViewModel
↓
TimerEngine
↓
AlarmManager → BroadcastReceiver
↓
Notification
```

### Source of Truth

Timers are stored in Room database using absolute timestamps instead of in-memory countdowns, ensuring correctness across lifecycle events.
This avoids drift and inconsistency caused by in-memory countdown timers.

### State Machine

SCHEDULED → FIRED  
SCHEDULED → CANCELLED

### Reconciliation

Triggered on app start or system events (e.g., reboot).

Timers are restored by comparing stored trigger time with current system time:
- Expired → marked as FIRED
- Active → rescheduled

## Features

- **User Notifications**: The app notifies users when the egg timer is done.
- **Four Predefined Doneness Levels**: Choose from four predefined doneness levels for cooking eggs.
- **Customized Doneness**: Set custom timers for any desired doneness.
- **Android Widgets Integration**: Use Android widgets to start and check timers directly from the home screen.
- **Recipe Display**: View recipes related to cooking eggs within the app.
- **Physical Egg Timer Display**: A series of physical egg timer products are displayed within the app.
- **Firebase Integration**: Products and recipe information are stored in Firebase.
- **No Backend Service**: The app operates entirely on the client-side without needing a backend service.

## Requirements

- Android Studio
- Android SDK
- Firebase (for data storage)

## Installation

1. Clone the repository:

    ```bash
    git clone https://github.com/yzhou677/EggTimerNotificationCompose.git
    cd EggTimerNotificationCompose
    ```

2. Open the project in Android Studio.

3. Set up Firebase:
    - Request access to the Firebase project by contacting the repository maintainer.
    - Add the provided `google-services.json` file to the `app` directory (ensure this file is included in your `.gitignore`).

4. Build the project and run on your Android device or emulator.

## Usage

1. **Setting a Timer**: Use the app interface or Android widgets to set a timer for your desired egg doneness.
2. **Notifications**: Receive a notification when the timer ends.
3. **Recipe Display**: Browse and view recipes related to cooking eggs, stored in Firebase.
4. **Physical Display**: View a series of physical egg timer products, with information stored in Firebase.


## Development

### Prerequisites

- Ensure you have the latest version of Android Studio installed.
- Set up Firebase for data storage.

### Building the Project

1. Clone the repository:

    ```bash
    git clone https://github.com/yzhou677/EggTimerNotificationCompose.git
    cd EggTimerNotificationCompose
    ```

2. Open the project in Android Studio.

3. Sync the project with Gradle files.

4. Add your Firebase configuration file (`google-services.json`) to the `app` directory.

5. Run the app on an Android device or emulator.

### Project Structure

- **`app/src/main/java/com/example/android/eggtimernotificationcompose/MainActivity`**: Contains the main source code for the application.
- **`app/src/main/res/`**: Contains the resource files (layouts, strings, etc.).
- **`app/google-services.json`**: Firebase configuration file (add this to your `.gitignore`).

### Testing

Run instrumentation tests with an emulator or device attached:

```bash
./gradlew connectedDebugAndroidTest
```

Compose UI tests (`EggTimerFlowTest`) cover the main timer flow. Espresso (`EggTimerWidgetEspressoTest`) covers the home-screen App Widget.

Practice notes (also useful interview talking points):
- Hilt swaps `TimerClockModule` for `ControllableTimerClock` via `@TestInstallIn`, so countdown tests advance time without `Thread.sleep`.
- Espresso cannot drive the launcher, so widget `RemoteViews` from `EggTimerWidgetProvider.buildWidgetRemoteViews` are applied in debug-only `WidgetHostActivity`.

See also [`AGENTS.md`](AGENTS.md) and [`.cursor/skills/android-ui-test/SKILL.md`](.cursor/skills/android-ui-test/SKILL.md).

## Contributing

1. Fork the repository.
2. Create your feature branch: `git checkout -b feature/your-feature-name`.
3. Commit your changes: `git commit -m 'Add some feature'`.
4. Push to the branch: `git push origin feature/your-feature-name`.
5. Open a pull request.
6. Request access to the Firebase project to test your changes with the live data.

