# SoloSpend — Expense Tracker

An offline-first Android expense tracker built with **Kotlin**, **Jetpack Compose (Material 3)**, **ViewModel + StateFlow**, and **Room (SQLite)**.

## Features

- **Budget Overview & Editor:** Displays remaining budget against a configurable monthly budget (default `₹10,000`), with a progress indicator, percentage spent, and a tap-to-edit **Set Monthly Budget** bottom sheet.
- **Spending Insights:** Shows total spent, total number of recorded expenses, and an estimated daily average.
- **Recent History:** Lists up to the 10 most recent expenses ordered by timestamp.
- **Add Expense Sheet:** Modal bottom sheet for entering an amount, choosing a category (`Dining`, `Grocery`, `Transport`, `Shopping`, `Bills`, `Health`, `Others`), and adding an optional note.
- **Local Persistence:** Automatically saves and reacts to expense updates via Room (`solo_spend_database`).

## Tech Stack

- **Language:** Kotlin `1.9.22` (Java `17` target)
- **UI:** Jetpack Compose (BOM `2023.08.00`) & Material 3
- **Architecture:** `AndroidViewModel` (`SoloSpendViewModel`) + Kotlin Coroutines / `StateFlow` + `collectAsStateWithLifecycle`
- **Database:** Room `2.6.1` (`room-runtime`, `room-ktx`, `room-compiler` via `kapt`)
- **Build System:** Android Gradle Plugin `8.2.2` with Gradle `8.5`
- **Android SDK:** `minSdk = 26`, `compileSdk = 34`, `targetSdk = 34`

## Project Structure

```text
.
├── .gitignore
├── README.md
└── android_compose_app/
    ├── build.gradle.kts
    ├── gradle.properties
    ├── settings.gradle.kts
    ├── gradlew / gradlew.bat
    ├── gradle/wrapper/
    └── app/
        ├── build.gradle.kts
        └── src/main/
            ├── AndroidManifest.xml
            ├── res/values/
            └── java/com/example/solospend/
                ├── MainActivity.kt
                ├── HomeScreen.kt
                ├── SoloSpendViewModel.kt
                ├── data/
                │   ├── AppDatabase.kt
                │   ├── ExpenseDao.kt
                │   └── ExpenseEntity.kt
                └── ui/theme/
                    └── Theme.kt
```

## Getting Started

### Prerequisites

- Android Studio (with Android SDK Platform 34)
- JDK 17
- An Android emulator or physical device running Android 8.0 (API 26) or higher

### Build & Run

1. Open the `android_compose_app/` directory in **Android Studio**, let Gradle sync, and click **Run**, **or** build from the terminal:

   ```bash
   cd android_compose_app
   ```

   On Windows (PowerShell / CMD):
   ```powershell
   .\gradlew.bat assembleDebug
   .\gradlew.bat installDebug
   ```

   On macOS / Linux:
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```

2. Launch the app (`com.example.solospend/.MainActivity`):
   ```bash
   adb shell am start -n com.example.solospend/.MainActivity
   ```
