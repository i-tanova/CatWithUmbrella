# CatWithUmbrella

CatWithUmbrella is an Android app that uses your location and the OpenWeather forecast to answer the question: “Do I need an umbrella?” It cycles through the forecast for today, tomorrow, and the weekend.

## Requirements

- Android Studio version compatible with Android Gradle Plugin 9.2.1
- JDK 21
- Android SDK Platform 37
- A device or emulator with Google Play services and location enabled

## Open and build

Open the repository root in Android Studio and sync the Gradle project. To build a debug APK from the command line:

```shell
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

The app requires location permission to get a forecast for the device's current location. On an emulator, set a simulated location in the emulator's **Extended controls > Location** panel. Notification permission is requested on Android 13 and later for scheduled rain alerts.

## How it works

- The UI is built with Jetpack Compose and Material 3.
- The app gets a current location through Google Play services, then requests the OpenWeather five-day forecast.
- The screen cycles from today to tomorrow after 3 seconds, then to the weekend after another 4 seconds. Tap the screen to restart the cycle.
- WorkManager checks for tomorrow's rain every 6 hours when an unmetered network is available. If rain is forecast, the worker posts a notification.
- Debug builds log location and forecast progress with Timber and log HTTP request summaries with OkHttp.

## Configuration

The app reads the OpenWeather API key from Gradle properties and exposes it to the app as a BuildConfig field.

Add your key to the ignored `local.properties` file in the repository root. Keep any existing settings such as `sdk.dir`, and put the key on its own line:

```properties
OPENWEATHER_API_KEY=your_openweather_api_key
```

You can also provide the property globally in `~/.gradle/gradle.properties` or for one build with `-POPENWEATHER_API_KEY=your_openweather_api_key`.

Never put the real key in this README or commit it. `local.properties` is ignored by Git, while global Gradle properties remain outside the repository.

Dependency versions are maintained in `gradle/libs.versions.toml`.
