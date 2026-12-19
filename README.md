# GoDoCards

GoDoCards is an Android quiz application written in **Kotlin** with **Jetpack Compose** and **Material 3**. It turns your
lock screen into a bite-sized trivia game and manages a spaced-repetition card system (FSRS) so you can learn anything
in the moments before you unlock your phone.

## Features

- **Lock screen trivia** — A transparent overlay activity shows random questions the moment your screen wakes while the
  keyguard is locked. Answer correctly and it auto-advances; swipe away or press "Back to Lock Screen" to dismiss it.
- **Deck & card system** — Create decks and cards with 7 supported card types:
    - Flashcard
    - Sentence Builder
    - Note
    - Multiple Choice
    - Binary Choice (true / false)
    - Fill in the Blank
    - Matching Pairs
- **Spaced repetition (FSRS)** — Card scheduling powered by the [FsrsKt](https://github.com/therockyt/fsrskt) FSRS
  implementation, with configurable maximum new cards per day and fast-skip behavior.
- **Settings** — Theme (system / light / dark), Material You dynamic colors, lock-screen toggle, and scheduler
  configuration.
- **Local persistence** — Room 3 database for decks, cards, review logs, and notes; DataStore Preferences for settings.

## Lock Screen Quiz

The lock screen experience works like this:

1. `LockScreenService` runs as a foreground service and listens for `ACTION_SCREEN_ON`.
2. When the screen turns on while the keyguard is still locked, it launches `LockScreenActivity`.
3. `LockScreenActivity` renders itself *above* the keyguard (`setShowWhenLocked`), blurs the background, and shows
   `QuizScreen` filled from the bundled trivia deck.
4. The activity closes itself automatically when the user unlocks (`ACTION_USER_PRESENT`), turns the screen off, or
   dismisses the quiz.

Because it draws over other apps, it requires the **"Display over other apps"** (`SYSTEM_ALERT_WINDOW`) permission,
which the app requests when you enable the feature in Settings. A `BootReceiver` restarts the service after reboot or
app update.

## Tech Stack

| Area              | Choice                                        |
|-------------------|-----------------------------------------------|
| Language          | Kotlin                                        |
| UI                | Jetpack Compose                               |
| Navigation        | AndroidX Navigation 3                         |
| Database          | Room 3 with bundled SQLite                    |
| Settings          | DataStore Preferences                         |
| Serialization     | kotlinx.serialization (JSON)                  |
| Code generation   | KSP (Room compiler)                           |
| Spaced repetition | [FsrsKt](https://github.com/therockyt/fsrskt) |
| Build             | Gradle with version catalog                   |

Minimum SDK is **24**, target/compile SDK is **37**.

## Getting Started

This is a Kotlin Multiplatform project targeting Android, iOS, Web, Desktop (JVM), Server.

* [/app/iosApp](./app/iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose
  Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/app/shared](./app/shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
    - [commonMain](./app/shared/src/commonMain/kotlin) is for code that’s common for all targets.
    - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
      For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
      the [iosMain](./app/shared/src/iosMain/kotlin) folder would be the right place for such calls.
      Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./app/shared/src/jvmMain/kotlin)
      folder is the appropriate location.

* [/core](./core/src) is for the code that will be shared between all targets in the project.
  The most important subfolder is [commonMain](./core/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

* [/server](./server/src/main/kotlin) is for the Ktor server application.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and
options:

- Android app: `./gradlew :app:androidApp:assembleDebug`
- Desktop app:
    - Hot reload: `./gradlew :app:desktopApp:hotRun --auto`
    - Standard run: `./gradlew :app:desktopApp:run`
- Server: `./gradlew :server:run`
- Web app:
    - Wasm target (faster, modern browsers): `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
    - JS target (slower, supports older browsers): `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/app/iosApp](./app/iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :app:shared:testAndroidHostTest`
- Desktop tests: `./gradlew :app:shared:jvmTest`
- Server tests: `./gradlew :server:test`
- Web tests:
    - Wasm target: `./gradlew :app:shared:wasmJsTest`
    - JS target: `./gradlew :app:shared:jsTest`
- iOS tests: `./gradlew :app:shared:iosSimulatorArm64Test`