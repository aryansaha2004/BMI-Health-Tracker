# BMI & Health Tracker

An Android-based **BMI Calculator and Health Tracking Application** developed using **Kotlin, XML, and Room Database**. The application helps users calculate their Body Mass Index (BMI), understand their weight category, and track their BMI history.

## Features

- **BMI Calculation:** Calculate BMI using height and weight.
- **BMI Category:** Display the corresponding BMI category.
- **Healthy Weight Range:** Show the recommended healthy weight range.
- **Health Tips:** Provide useful health-related tips.
- **BMI Indicator:** Visually represent the calculated BMI.
- **BMI History:** Save and view previous BMI records.
- **Delete Records:** Delete individual records or clear all history.
- **User Profile:** Create and update personal profile information.
- **BMI Statistics:** View BMI-related statistics.

## Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Application development |
| XML | User interface design |
| Android Studio | Development environment |
| Room Database | Local data storage |
| SQLite | Database engine |
| Gradle | Build automation |

## Project Structure

```text
BMI-Health-Tracker/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/com/aryan/bmicalculator/
│           │   ├── MainActivity.kt
│           │   ├── ResultActivity.kt
│           │   ├── HistoryActivity.kt
│           │   ├── ProfileActivity.kt
│           │   ├── ProfileSetupActivity.kt
│           │   ├── StatisticsActivity.kt
│           │   │
│           │   └── database/
│           │       ├── BMIRecord.kt
│           │       ├── BMIRecordDao.kt
│           │       ├── UserProfile.kt
│           │       ├── UserProfileDao.kt
│           │       └── AppDatabase.kt
│           │
│           └── res/
│               └── layout/
│                   ├── activity_main.xml
│                   ├── activity_result.xml
│                   ├── activity_history.xml
│                   ├── activity_profile.xml
│                   ├── activity_profile_setup.xml
│                   └── activity_statistics.xml
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

*Note: The structure above highlights the main application files.*

## BMI Formula

BMI is calculated using the following formula:

**BMI = Weight (kg) / Height (m)²**

For example:

- Weight: 65 kg
- Height: 1.70 m
- BMI: 65 / (1.70 × 1.70) = 22.49

## Installation and Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/aryansaha2004/BMI-Health-Tracker.git
   ```

2. Open Android Studio.

3. Select **Open** and choose the cloned project folder.

4. Wait for Gradle Sync to complete.

5. Connect an Android device or start an emulator.

6. Click **Run** to build and launch the application.

## Database

The application uses **Room Database**, which is built on top of SQLite, to store user profile information and BMI records locally on the device.

## Developer

**Aryan Saha**

- GitHub: [@aryansaha2004](https://github.com/aryansaha2004)
- Project Repository: [BMI-Health-Tracker](https://github.com/aryansaha2004/BMI-Health-Tracker)

---

⭐ If you find this project useful, consider giving it a star!

**Developed with Kotlin and Android Studio.**
