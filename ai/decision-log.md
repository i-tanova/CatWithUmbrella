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

## 2026-12-08: Hide the unknown result while forecast data loads

- **Decision:** Show a loading indicator instead of the "Not sure" result and forecast-unavailable message while forecast data is being fetched.
- **Context and rationale:** An unknown result describes missing forecast information, not an in-progress request.
- **Consequences:** Loading and unavailable forecast states are visually distinct.
