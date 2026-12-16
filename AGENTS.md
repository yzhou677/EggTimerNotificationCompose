# Agent rules — EggTimerNotificationCompose

- **UI**: Main screens are Jetpack Compose. XML layouts are only for the home-screen App Widget (`widget_eggtimer` / `widget_button`).
- **DI**: Hilt. Instrumentation tests replace production `TimerClockModule` with `FakeTimerClockModule` via `@TestInstallIn` + `ControllableTimerClock`.
- **Time in tests**: Never `Thread.sleep` or wall-clock waits. Advance time with `ControllableTimerClock` (`advanceBy` / `hasPendingDelays`).
- **Run instrumentation tests** (device or emulator attached):

  ```bash
  ./gradlew connectedDebugAndroidTest
  ```

- **Test-only code** belongs in `src/debug` or `src/androidTest`, never `src/main`. Small `@VisibleForTesting` hooks in main (e.g. `EggTimerWidgetProvider.buildWidgetRemoteViews`) are OK.
- **Espresso / Compose**: Prefer standard APIs (`createAndroidComposeRule`, `onView` / `withId` / `perform(click())`). If an emulator issue appears (e.g. no window focus), find the root cause before adding a workaround — do not commit soft-emulator-only hacks.
- **More detail**: see `.cursor/skills/android-ui-test/SKILL.md` and the README Testing section.
