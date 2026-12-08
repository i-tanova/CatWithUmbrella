# Architecture

- Keep all UI code in `app/src/main/java/com/tacocat/catwithumbrella/ui/`.
- Do not access repositories directly from UI code. Keep the data flow as UI -> ViewModel (owns UI state) -> Repository -> ViewModel updates state with the result -> UI re-renders.

# UI rules

- Put each screen in its own Kotlin file; do not define multiple screens in one file.
- Provide a Compose preview for every screen.
- Add and maintain UI tests for screen behavior.
- Keep reusable UI components separate from screen files when they are shared across screens.

# Project guidance

- Act as an expert Android engineer.
- This is a minimalist weather app that shows only the basics. Keep the experience focused and avoid overwhelming users.
- The technology stack is Jetpack Compose, the Navigation library, and Room.
- This is a learning project. Follow Android best practices and prioritize clear, high-quality code that demonstrates them.

# Decision log

- Read `ai/decision-log.md` before making a related product or architecture decision.
- Whenever a product, architecture, privacy, or implementation decision is made, add it to `ai/decision-log.md` in the same change.
- Include the date, decision, context and rationale, and meaningful consequences. Preserve prior entries; mark superseded decisions instead of silently replacing them.

# Secrets policy

- Never expose API keys, tokens, passwords, private certificates, or other secrets in source code, resource files, logs, commits, screenshots, responses, or documentation examples.
- Keep secrets in ignored local configuration or Gradle properties; never add them to tracked Gradle files or shared constants.
- Before completion, scan changed files for secret values and redact or remove any secret that is found.
- If an existing secret is discovered in source control, report it clearly and recommend revoking and rotating it.
