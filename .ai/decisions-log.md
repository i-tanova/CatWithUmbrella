# Decision log

## 2026-12-08: Reuse saved location and refresh on demand

- **Decision:** Persist the last fetched latitude and longitude in Preferences DataStore. On app launch, load that saved location and use it for the forecast without requesting a fresh fix. Let the user refresh by tapping the location label and refresh icon; accept a fresh or at-most-one-minute cached fix first, then fall back to the fused last-known location if needed, and save the resolved location. Scheduled rain checks may request a fresh fix only when background location permission is granted; persist it only when fresh. If no device location is available, use the saved location for the check.
- **Context and rationale:** Avoid requesting location on every app launch and keep a usable forecast location between sessions. Make user-initiated refresh explicit, while allowing scheduled checks to update location only with the user's background permission.
- **Consequences:** Foreground location permission is requested when the user refreshes. Android 10 and later require background location permission for scheduled fresh updates. Declining it does not block manual refresh; scheduled checks fall back to saved coordinates. Location coordinates remain local in DataStore.

## 2026-12-08: Log location and refresh state transitions in debug builds

- **Decision:** Log each `WeatherUiState` change from `WeatherScreen`, the `refreshLocation()` lifecycle, and `LocationRepository` operations with Timber in debug builds. Include permission outcomes, whether fresh, fused last-known, or saved locations are available, persistence actions, refresh errors, and request outcomes. Do not log coordinates, the resolved location name, exception messages, or other location details.
- **Context and rationale:** Make state-flow behavior observable during development without exposing the user's location in logs or changing release behavior.
- **Consequences:** Developers can follow state changes in Logcat using the `WeatherScreen`, `WeatherViewModel`, and `LocationRepository` tags; release builds do not emit these diagnostic logs.

## 2026-12-08: Use a project-owned refresh vector

- **Decision:** Render the location refresh symbol from an app vector drawable instead of Compose Material `Icons.Filled`.
- **Context and rationale:** The Compose preview failed to load `Icons.Filled` at runtime. The app-owned resource avoids that preview class-loading dependency.
- **Consequences:** The refresh control remains available in previews without adding a separate Material icons runtime dependency.

## 2026-12-08: Show the resolved location name before loading the forecast

- **Decision:** Update UI state with the reverse-geocoded location name as soon as it is available, before requesting forecast data.
- **Context and rationale:** A slow or failed forecast request should not prevent the location label from appearing.
- **Consequences:** The location name can remain visible even when forecast data is still loading or unavailable.

## 2026-12-08: Show rain expectation separately from the dominant condition

- **Decision:** Set `rainExpected` when any forecast entry for the selected day predicts rain, drizzle, or a thunderstorm; show `condition` as the most common condition across that day's entries.
- **Context and rationale:** A day can be mostly cloudy while still having rain in one or more forecast intervals, so the two values communicate different parts of the forecast.
- **Consequences:** A state such as `rainExpected=true` with `condition=Cloudy` is valid and means rain is expected at some point, while cloudy is the dominant condition for the day.

## 2026-12-08: Prevent forecast loading screen flashes

- **Decision:** Show the animated `DropsLoadingScreen` instead of the "Not sure" result and forecast-unavailable message while forecast data is being fetched, and keep it visible for at least two seconds.
- **Context and rationale:** An unknown result describes missing forecast information, not an in-progress request; a minimum display time prevents a brief fetch from causing a distracting flash.
- **Consequences:** Loading and unavailable forecast states are visually distinct, and fast forecast responses do not immediately dismiss the loading animation.

## 2026-12-08: Animate loading-to-weather transitions

- **Decision:** Transition between loading screens and the weather screen with a 350 ms fade and subtle upward entrance.
- **Context and rationale:** Replace the abrupt screen swap with a restrained transition that fits the app's minimal interface.
- **Consequences:** Location and forecast loading states ease into the weather screen without changing loading or forecast behavior.

## 2026-12-08: Separate location refresh progress from forecast loading

- **Decision:** Stop the location-refresh spinner when device coordinates are resolved and saved; keep forecast loading represented separately. Use the forecast response's city name when reverse geocoding does not provide one.
- **Context and rationale:** Resolving a location and loading its forecast are separate operations, and a generic location label should not persist when the weather service supplies a city name.
- **Consequences:** The location control returns to its refresh icon while forecast data loads, and the resolved city name can fall back to the API response.

## 2026-12-08: Show the loading screen during location and forecast requests

- **Decision:** Keep `LocationLoadingScreen` for location resolution and show the supplied dark `DropsLoadingScreen` design, with falling raindrops, during forecast loading.
- **Context and rationale:** Avoid exposing a partially populated weather screen while its required data is not ready.
- **Consequences:** The forecast screen shows the location name when known and distinct loading status; the weather screen appears after forecast data is ready.

## 2026-12-08: Automatically fetch location when no saved location exists

- **Decision:** On startup, use a saved location when available; otherwise automatically request foreground location and fetch the current location. Keep the location name visible on the main screen beside an icon-only refresh button, and offer the same icon-only retry on the loading screen if the initial fetch is unavailable.
- **Context and rationale:** Avoid requiring an extra tap to initialize the app when it has no saved location, while keeping refresh as an explicit action once the main screen is available.
- **Consequences:** If foreground permission has not been granted, the app requests it during startup. The location-loading screen shows progress and offers a retry only if location is unavailable.

## 2026-12-22: Share weather and location rules through injected layers

- **Decision:** Use Hilt with KSP for constructor injection into a plain `WeatherViewModel` and a WorkManager `@HiltWorker`. Keep platform access and network response mapping in data sources behind repositories. Share location refresh and forecast interpretation in domain use cases.
- **Context and rationale:** Global repositories coupled the screen and worker to Android services and the network response format. Both consumers need the same day boundaries and rain rules but different location persistence policies.
- **Consequences:** Tests can supply fake repositories and a fixed clock. The application supplies WorkManager's Hilt factory on demand and schedules the same unique six-hour check. Foreground refresh can save a fused last-known fix; scheduled checks only persist fresh fixes. The existing DataStore remains the source of saved coordinates. Room caching is deferred, so each forecast still requires the network.

## 2026-12-22: Scope weather state to one Navigation 3 destination

- **Decision:** Host one weather destination in Navigation 3. Its ViewModel owns startup, permission sequencing and mutually exclusive loading, ready and unavailable phases. The route launches Android permission requests and reports results. Compose retains animation timing.
- **Context and rationale:** Activity-local startup flags could reset during recreation. Loading is transient, not a screen the user should navigate back to. A failed forecast after a successful location update is not a location failure.
- **Consequences:** Pending permission requests survive configuration changes without relaunching. Foreground denial does not cause an automatic request loop. A failed refresh retains the previous forecast if location resolution fails; forecast failures show the unavailable state with any resolved city name.

## 2026-12-22: Keep request URLs out of debug logs

- **Decision:** Remove HTTP request logging and log progress and failure categories rather than raw request errors or geocoder messages. This refines the 2026-12-08 debug logging decision.
- **Context and rationale:** OpenWeather query parameters include credentials and coordinates, even in a basic request summary.
- **Consequences:** Debug builds still report state transitions and availability, but no longer print request URLs or potentially sensitive service messages.

## 2026-12-22: Keep one project decision log

- **Decision:** Maintain `.ai/decisions-log.md` as the project decision log. Record decisions and their rationale in the same change, and summarize current architecture choices in `README.md`.
- **Context and rationale:** The previous log lived at `ai/decision-log.md`. Keeping two active logs would split the history and make it unclear where to look for the reasoning behind a change.
- **Consequences:** The previous path initially pointed here (see [removal of the redirect](#2026-12-22-remove-the-unused-ai-directory)). Contributors can find current choices in the README and trace their history, trade-offs and replacements in this log.

## 2026-12-22: Remove the unused ai directory

- **Decision:** Delete the `ai/` directory and its redirect, superseding the redirect in the previous entry.
- **Context and rationale:** The README and agent instructions already link directly to `.ai/decisions-log.md`. The old directory served no other purpose.
- **Consequences:** Old links to `ai/decision-log.md` no longer work. The full decision history remains here.
