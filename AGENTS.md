# Architecture

- Keep all UI code in `app/src/main/java/com/tacocat/catwithumbrella/ui/`.
- Activities and composables must not access repositories directly. Send actions to the ViewModel, which calls domain use cases or repositories and exposes immutable UI state back to the screen.

# UI rules

- Put each screen in its own Kotlin file; do not define multiple screens in one file.
- Provide a Compose preview for every screen.
- Add and maintain UI tests for screen behavior.
- Keep reusable UI components separate from screen files when they are shared across screens.

# Project guidance

- Act as an expert Android engineer.
- This is a minimalist weather app that shows only the basics. Keep the experience focused and avoid overwhelming users.
- Use Jetpack Compose, Navigation 3, Hilt, WorkManager and Preferences DataStore. Room forecast caching is deferred.
- This is a learning project. Follow Android best practices and prioritize clear, high-quality code that demonstrates them.

# Decision log

- Read [`.ai/decisions-log.md`](.ai/decisions-log.md) before making a project decision. It is the single source of decision history.
- Whenever a project decision is made or revised (including product, UX, architecture, implementation, tooling or privacy), append an entry in the same change. Record why the choice was made so future contributors can understand the trade-offs without reconstructing them from code.
- Follow the existing format: `## YYYY-MM-DD: Short title`, then **Decision**, **Context and rationale** (the problem, why this option was chosen and alternatives considered, if any), and **Consequences** (benefits, costs and limitations).
- Preserve prior entries. When changing a decision, mark the old entry as superseded and link to its replacement. Keep the architecture summary in `README.md` current when architecture choices change.

# Secrets policy

- Never expose API keys, tokens, passwords, private certificates, or other secrets in source code, resource files, logs, commits, screenshots, responses, or documentation examples.
- Keep secrets in ignored local configuration or Gradle properties; never add them to tracked Gradle files or shared constants.
- Before completion, scan changed files for secret values and redact or remove any secret that is found.
- If an existing secret is discovered in source control, report it clearly and recommend revoking and rotating it.
