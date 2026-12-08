# Decision log

## 2026-12-08: Reuse saved location and refresh on demand

- **Decision:** Persist the last fetched latitude and longitude in Preferences DataStore. On app launch, load that saved location and use it for the forecast without requesting a fresh fix. Let the user refresh by tapping the location label and refresh icon; save a successful fresh fix. Scheduled rain checks may request and save a fresh fix only when background location permission is granted. If permission is unavailable or no fresh fix can be obtained, use the saved location for the check.
- **Context and rationale:** Avoid requesting location on every app launch and keep a usable forecast location between sessions. Make user-initiated refresh explicit, while allowing scheduled checks to update location only with the user's background permission.
- **Consequences:** Foreground location permission is requested when the user refreshes. Android 10 and later require background location permission for scheduled updates. Declining it does not block manual refresh; scheduled checks fall back to saved coordinates. Location coordinates remain local in DataStore.
