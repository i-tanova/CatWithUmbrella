# CatWithUmbrella

CatWithUmbrella is an Android app that uses your location and the OpenWeather forecast to answer the question: “Do I need an umbrella?” Select today, tomorrow, or the weekend to see the forecast.

## Screenshots

<p align="center">
  <img src="screenshots/weather-screen.png" alt="Weather forecast screen" width="250">
  <img src="screenshots/location-loading.png" alt="Location loading screen" width="250">
  <img src="screenshots/forecast-loading.png" alt="Forecast loading screen" width="250">
</p>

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

The app reuses its saved location on launch. If none is saved, it requests foreground location permission and fetches the device's current location automatically; if that location cannot be fetched, use the retry option on the loading screen. On the main screen, tap the location control to refresh it. On an emulator, set a simulated location in the emulator's **Extended controls > Location** panel. Background location is required for scheduled checks to refresh the location while the app is closed. Notification permission is requested on Android 13 and later for scheduled rain alerts.

## How it works

- The UI is built with Jetpack Compose and Material 3.
- The app requests the OpenWeather five-day forecast for its saved coordinates.
- Google Play services gets a fresh fix when no location is saved at launch, when the user taps the main-screen location control, or when a scheduled rain check has background permission. Fresh fixes are saved, and app launch reuses the saved coordinates.
- Scheduled location updates on Android 10 and later require background location access. If that access is not granted, scheduled checks use the saved location.
- The answer reflects whether rain is expected at any point in the selected period. The row icon shows the most common condition.
- WorkManager checks for tomorrow's rain every 6 hours when an unmetered network is available. If rain is forecast, the worker posts a notification.
- Debug builds log progress with Timber without logging request URLs, coordinates, or place names.

## Architecture choices

The app uses **MVVM with unidirectional data flow**, following [Android's architecture guide](https://developer.android.com/topic/architecture). `WeatherScreen` sends user actions to `WeatherViewModel` through callbacks. The ViewModel calls use cases or repositories and publishes an immutable `WeatherUiState` through `StateFlow`. `WeatherRoute` collects that state with lifecycle awareness and passes it back to the screen.

| Choice | Why |
| --- | --- |
| One Navigation 3 destination (`ui/weather`) | Loading, permission prompts and forecast results are states of the same task. Back should never return to a loading animation. |
| ViewModel-owned state, Compose-owned Android interactions | The ViewModel coordinates startup and permission requests across configuration changes. The route launches system dialogs and reports results, so the ViewModel needs no Android `Context`. |
| Shared use cases (`domain/usecase`) | The screen and `RainCheckWorker` use the same clock and rain rules. A manual refresh can save a last-known fix, while a scheduled check only saves a fresh one. |
| Repositories and data sources (`data`) | Retrofit responses, geocoding and device location APIs stay behind repository interfaces. Changes to the network format do not require changes to the screen or worker. |
| Hilt constructor injection (`di`) | The app supplies dependencies to both the ViewModel and WorkManager. Tests can substitute fake repositories and a fixed clock. |
| Preferences DataStore for coordinates | The app only needs the last coordinate pair between sessions. Room caching is deferred, so a new forecast requires a network connection. |

The [project decision log](.ai/decisions-log.md) records why each choice was made and what it means for the project.

## Tests

Run JVM tests with `./gradlew :app:testDebugUnitTest` and the Compose and DataStore tests on a connected emulator or device with `./gradlew :app:connectedDebugAndroidTest`.

## Configuration

The app reads the OpenWeather API key from Gradle properties and exposes it to the app as a BuildConfig field.

Add your key to the ignored `local.properties` file in the repository root. Keep any existing settings such as `sdk.dir`, and put the key on its own line:

```properties
OPENWEATHER_API_KEY=your_openweather_api_key
```

You can also provide the property globally in `~/.gradle/gradle.properties` or for one build with `-POPENWEATHER_API_KEY=your_openweather_api_key`.

Never put the real key in this README or commit it. `local.properties` is ignored by Git, while global Gradle properties remain outside the repository.

Dependency versions are maintained in `gradle/libs.versions.toml`.
