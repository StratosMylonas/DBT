# DBT

DBT is a personal Android app for recording glucose measurements and keeping the notes that go with them: a calendar, a recent list, a weekly book, a simple chart, a patient and doctor profile, and measurement reminders.

It is a student project and a portfolio example. It is not a medical device, and it must not be used to make treatment decisions.

## What the app does

The phone app stores what you type in. A new measurement asks for a value in mg/dl and one of four labels: Breakfast, Lunch, Dinner, or Sleep. Those labels are what the weekly book uses to fill its grid.

Saved data stays in a local SQLite database on the phone (`Measurements.db`). The app does not send it to a server. Android backup of the app is turned off so that database is not included in device backups.

From the home screen you can open:

- New Measurement
- Calendar, which lists readings for the day you select
- Measurements List, newest first, with delete
- MedBook, with patient profile, doctor profile, and the weekly book
- Statistics, a bar chart of readings from the last 24 hours
- Reminder, a daily notification at the times you turn on

## Screenshots

Captured on an Android 14 emulator with test readings.

| Home | New measurement | Measurements list |
| --- | --- | --- |
| <img src="docs/screenshots/home.png" width="220" alt="Home screen"> | <img src="docs/screenshots/new-measurement.png" width="220" alt="New measurement screen"> | <img src="docs/screenshots/measurements-list.png" width="220" alt="Measurements list"> |

| Calendar | Statistics |
| --- | --- |
| <img src="docs/screenshots/calendar.png" width="220" alt="Calendar day view"> | <img src="docs/screenshots/statistics.png" width="220" alt="Statistics chart"> |

## Arduino sketch

`Arduino/sketch/sketch.ino` is the companion prototype for a custom meter. It reads an analog pin, shows a value on a 16x2 LCD, and prints voltages and then a rounded mg/dl number on serial at 9600 baud. The conversion in the sketch is `voltage * 53 + 14`. That is an undocumented student calibration, not a clinical formula.

The current phone screens do not open a Bluetooth connection. `DeviceListActivity` is still in the project from the earlier device list, and it is not launched from the home screen. A 2022 change replaced the connect button with manual entry.

## Project layout

- `app/src/main/java/com/example/stratos/dbtv02/` activities, SQLite access, and the small date and validation helpers
- `app/src/main/res/` layouts, drawables, and strings
- `app/src/main/assets/` chart fonts
- `app/src/test/` JVM unit tests for dates, measurement input, profile fields, and reminder times
- `Arduino/sketch/` the meter sketch

The application id is still `com.example.stratos.dbtv02`, so an existing install keeps its database.

## Run it locally

You need JDK 17 and Android SDK 34. Android Studio creates `local.properties` with your SDK path. That file is not committed.

From the project root:

```bat
gradlew.bat assembleDebug
gradlew.bat test
gradlew.bat lint
```

Install `app/build/outputs/apk/debug/app-debug.apk` on a device or emulator, or use Android Studio's Run action. The launcher activity is the splash screen.

The Arduino sketch is uploaded with the Arduino IDE. It is not part of the Gradle build.

## Tests

`gradlew.bat test` runs the local unit tests. They cover:

- stored timestamps (`yyyy-MM-dd HH:mm:ss`) versus the dates shown on screen (`dd-MM-yyyy`)
- which measurement text the save button accepts
- patient and doctor field checks
- the next time a reminder should fire

There is no device test suite. The old instrumentation stub used an API that current Android SDKs do not provide.

## Limitations

- Readings are entered by hand.
- The weekly book leaves a cell blank unless the reading's type is Breakfast, Lunch, Dinner, or Sleep. Older rows saved before that choice existed stay blank.
- Statistics shows the last 24 hours, not the seek-bar sample chart this screen used to copy.
- On Android 13 and newer, a reminder stays off until notification permission is allowed. If the phone blocks exact alarms, the app schedules a normal alarm instead.
- Reminders are registered again after the phone boots.
- Saving the chart to the gallery still uses the old storage permission and can fail on current Android versions.
- Profile and measurement text is stored without encryption. Treat a phone that has this app installed as holding personal health and contact data.
- Raising the database version does not delete existing rows. It also does not migrate new columns; the schema is still the original four tables.

## Third-party code

- [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart) 3.1.0, Apache License 2.0. The statistics screen is based on that library's bar chart example.
- Open Sans font files under `app/src/main/assets/`, Apache License 2.0.
