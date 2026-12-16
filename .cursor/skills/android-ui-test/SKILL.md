---
name: android-ui-test
description: Write or extend Compose and Espresso UI tests in EggTimerNotificationCompose. Use when adding instrumentation tests, timer-flow coverage, or home-screen App Widget Espresso tests.
---

# Android UI tests (this repo)

## Compose screens (main timer flow)

1. Use `@HiltAndroidTest` + `createAndroidComposeRule<MainActivity>()`.
2. Inject `ControllableTimerClock` (provided by `FakeTimerClockModule` via `@TestInstallIn` replacing `TimerClockModule`).
3. Match UI with Compose semantics / `EggTimerTestTags` (`onNodeWithTag`, `onNodeWithText`, etc.).
4. Drive countdown with `timerClock.advanceBy(...)` — never `Thread.sleep`.

Reference: `EggTimerFlowTest`.

## Home-screen App Widget (Espresso)

Espresso cannot drive the launcher App Widget host.

1. Build the same tree with `EggTimerWidgetProvider.buildWidgetRemoteViews`.
2. Apply it in debug-only `WidgetHostActivity` (`app/src/debug/.../widget/`).
3. Drive with Espresso: `onView` / `withId` / `withText` / `perform(click())` / `check(matches(...))`.
4. Assert button clicks with Instrumentation `addMonitor(MainActivity::class.java.name, ...)` — PendingIntent goes through AMS, not Espresso-Intents. Check the deep-link `Intent` data (`softness_level`).

Reference: `EggTimerWidgetEspressoTest`.

## Run

```bash
./gradlew connectedDebugAndroidTest
```

## Checklist before finishing

- [ ] No `Thread.sleep` / wall-clock waits; timer tests use `ControllableTimerClock`
- [ ] No emulator-only hacks committed (force-click, focus flags, inflated ADB timeouts, etc.)
- [ ] Test-only helpers stay in `src/debug` or `src/androidTest` (small `@VisibleForTesting` in main OK)
- [ ] Old + new instrumentation tests green
- [ ] PR lists each new test in plain English
