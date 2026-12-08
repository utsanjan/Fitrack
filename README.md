<h1 align="center">
  <a href="https://github.com/utsanjan/Fitrack">
    <img src="docs/icon.png" alt="Fitrack" width="128">
  </a>
  <br>
  Fitrack
</h1>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/offline-100%25-blue" alt="Works offline">
  <img src="https://img.shields.io/badge/ads-none-brightgreen" alt="No ads">
  <a href="https://github.com/utsanjan/Fitrack/releases"><img src="https://img.shields.io/github/v/release/utsanjan/Fitrack?color=1B69C9" alt="Latest release"></a>
</p>

<p align="center">
  An offline workout log and body tracker for Android:<br>log your sets, watch your lifts go up, and keep<br>an eye on your weight and measurements.
</p><br>

<p align="center">
  <a href="https://github.com/utsanjan/Fitrack/releases/latest">
    <img src="https://img.shields.io/badge/Download-APK-1B69C9?style=for-the-badge&logo=android&logoColor=white" alt="Download the APK" height="40">
  </a>
</p><br>
<p align="center">
  <img src="docs/screenshots/slide-1.webp" width="120" height="213" alt="Log a set in seconds">
  <img src="docs/screenshots/slide-2.webp" width="120" height="213" alt="Rest timer, built in">
  <img src="docs/screenshots/slide-3.webp" width="120" height="213" alt="Watch your lifts go up">
  <img src="docs/screenshots/slide-4.webp" width="120" height="213" alt="More than the scale">
  <img src="docs/screenshots/slide-5.webp" width="120" height="213" alt="Measure your progress">
  <img src="docs/screenshots/slide-6.webp" width="120" height="213" alt="Light or dark, always offline">
</p>

## Features

- **Log sets fast.** Pick an exercise, enter sets, reps and weight, and tap Add. Your latest sets show right below the form, with one tap to copy or delete.
- **Strength and cardio.** Sets, reps and weight in kg or lb; distance and duration in km or miles.
- **Rest timer.** Starts after each set and tells you when rest is over, with optional vibration and sound. A stopwatch is one tap away in the top bar.
- **Progress graphs.** Heaviest weight and more for each exercise, over all time, the last year, month or week, plus a full history grouped by date.
- **Your exercise library.** Build your own list of exercises, each with a photo and notes, and search it by name.
- **Body tracking.** Weight, body fat, muscle and water, with BMI, FFMI and RFM worked out from your profile. Chest, waist, arms, thighs and more each get their own chart and history.
- **Several profiles.** Keep everyone in the house on one phone and switch from the top bar.
- **Built-in music player** for a folder of songs on your phone. It collapses to a mini bar, or you can hide it in Settings.
- **Your data, your call.** Export to CSV, import from CSV, or delete everything, all from Settings.
- **Light and dark theme**, or follow the system, with Material 3 design, home-screen shortcuts and per-app language on Android 13+.
- **Private.** Fully offline: no internet permission, no ads, no analytics and no accounts. See the [privacy policy](PRIVACY.md).

## What you can track

| Workouts | Body |
|---|---|
| **Strength**: sets, reps and weight (kg or lb) | **Weight**, with BMI, FFMI and RFM |
| **Cardio**: distance (km or mi) and duration | **Body fat, muscle and water** (%) |
| **Rest**: a timer after each set, plus a stopwatch | **Measurements**: chest, waist, hips, biceps, thighs, calves and more (cm or in) |
| **Progress**: graphs per exercise and a dated history | **Charts and history** for every measurement |

Units are set in **Settings**. Values are stored in metric and converted only for display, so switching units never changes your data.

## Privacy

Everything stays in the app's own storage on your phone. It only leaves the phone when you choose to: **Settings → Export data** saves CSV files to a folder you pick, and sharing a lift sends the text to the app you choose. If you've turned on Android's device backup, Android may also include the app's data in it. The full [privacy policy](PRIVACY.md) has the details.

Fitrack has no internet permission and doesn't ask for access to your camera, photos or files: photos come from Android's photo picker or camera app, and music from a folder you choose. The permissions it does use:

| Permission | Why |
|---|---|
| Notifications | "Rest is over" alerts and the music player controls |
| Exact alarms | Ending the rest timer on time |
| Vibration | The rest-timer alert |
| Foreground service (media playback) and wake lock | Keeping music playing with the screen off |

## How it works

Fitrack is a native Android app written in Java, with Material 3 components and a local SQLite database. The Java package is still `com.easyfitness`, from the app it is built on; the application ID is `com.utsanjan.fitrack`.

```
app/src/main/java/com/easyfitness/
├── MainActivity.java        # navigation drawer, top bar, profiles, export and import
├── fonte/                   # Workout: log sets, graphs, history
├── machines/                # Exercises: your library and exercise details
├── bodymeasures/            # Body Track: measurements, charts and history
├── WeightFragment.java      # Weight Track: weight, fat, muscle, water, BMI, FFMI
├── SettingsFragment.java    # units, rest timer, theme, language, your data
├── DAO/                     # SQLite access for records, exercises and profiles
├── graph/                   # charts
└── utils/                   # units, dates, dialogs, notifications, music player
```

## Building

You need Android Studio (or the Android SDK with compileSdk 37) and JDK 17 or newer.

```sh
git clone https://github.com/utsanjan/Fitrack.git
cd Fitrack
./gradlew installDebug     # build and install on a connected device or emulator
./gradlew testDebugUnitTest
```

`./gradlew assembleDebug` builds an APK without installing it, in `app/build/outputs/apk/debug/`.

## Compatibility

Android 8.0 (API 26) or newer, phones and tablets. Targets Android 17 (API 37). Available in English, French and German.

## Contributing

Bug reports, ideas and pull requests are welcome; please open an issue first for anything large. Translations are especially welcome: strings live in `app/src/main/res/values/strings.xml`, with French and German in `values-fr/` and `values-de/`.

## Credits

- Fitrack is built on [FastNFitness](https://github.com/brodeurlv/fastnfitness), an open-source fitness app.
- [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart) draws the graphs, and the icons are [Material Symbols](https://fonts.google.com/icons).
- The full list of libraries and licences is in the app under **About → Open-source licences**.

## Support and contact

If you enjoy the app, you can support it on [GitHub Sponsors](https://github.com/sponsors/utsanjan) or [Buy Me a Coffee](https://buymeacoffee.com/utsanjan).

Questions or ideas? Open an [issue](https://github.com/utsanjan/Fitrack/issues), message me on
[Instagram](https://www.instagram.com/utsanjan/), or check out my [YouTube channel](https://www.youtube.com/DopeSatan).
