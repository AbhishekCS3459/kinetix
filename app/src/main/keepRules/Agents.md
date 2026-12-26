ARCHITECTURE
- UI -> ViewModel -> Repository. Add use cases only for shared or complex logic.
- Features never depend on other features; shared code goes in core.
- One immutable UiState per screen. State flows down, events flow up.

KOTLIN
- Prefer val and immutable collections. No !! operator.
- Structured concurrency only. No GlobalScope, no runBlocking in app code.
- Inject dispatchers. Never block the main thread.
- Never swallow exceptions, including CancellationException.

COMPOSE
- No business logic or I/O in composables.
- Pass only the data a composable needs; give reusable ones a Modifier.
- No hardcoded colours, sizes of text or user-facing strings.

PERFORMANCE
- Lazy layouts for long lists, always with stable keys.
- No new dependency without a stated reason and its size cost.
- Check performance on release builds, not debug.

SECURITY AND PRIVACY
- No secrets or personal data in code, logs or version control.
- Request permissions only when needed. HTTPS only when APIs are added.

QUALITY
- Every ViewModel has unit tests; key flows have UI tests.
- Lint, tests and release build must pass before a task is done.
- Small changes; no unrelated refactoring. Ask when requirements are unclear.