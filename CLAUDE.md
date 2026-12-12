# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

ChessK is a real-time, room-based multiplayer chess app: a Spring Boot (Kotlin) backend, a Kotlin/Compose Multiplatform client, and a shared KMP protocol module. See `README.md` / `extended-README.md` for the product description.

## Repository layout: three composite builds

The root `settings.gradle.kts` only does `includeBuild` for three independent Gradle builds, each with its own `settings.gradle.kts` and wrapper:

- `chessk-common` — KMP library (`commonMain` only) holding the wire protocol shared by client and server: events, models, requests/responses, serialization constants.
- `chessk-backend` — Spring Boot app (JVM toolchain 25). Depends on `chessk-common` via dependency substitution of `com.techullurgy.chessk:chessk-common`.
- `chessk-frontend` — KMP/Compose client. Only the `:shared` module is currently included; `androidApp` is included too (`:androidApp:assembleDebug`); `desktopApp` exists on disk but is commented out in `chessk-frontend/settings.gradle.kts`. iOS target is disabled in `shared/build.gradle.kts`; enabled targets are Android (host tests), JVM, JS and wasmJs.

Version catalogs live in the root `gradle/` dir (`app`, `server`, `common`, `project` `.versions.toml`) with shared Kotlin/serialization/coroutines/datetime versions in `gradle/versions-shared.properties`. Each build's settings file wires these in, so change versions there, not per module. The wrapper properties are generated from `gradle/wrapper/gradle-wrapper.properties.template` by `gradle-wrapper-setup.sh` (requires `GRADLE_DISTRIBUTION_URL`).

## Source layout (Gradle only, no Amper)

Every module uses the same custom layout, applied by `gradle/source-layout.gradle` (`apply(from = ...)` in each module's build script; Kotlin files sit directly in the folders, there is no `kotlin/` level):

- `src/` = commonMain (JVM-only modules: main), `src@android/`, `src@ios/`, `src@jvm/`, `src@js/`, `src@wasmJs/`, `src@web/` = the matching platform source sets.
- `test/` = commonTest (JVM-only: test), `test@android/` = androidHostTest, `test@jvm/`, `test@ios/`, ...
- `resources/` (+ `resources@<target>/`), `testResources/`; Compose resources in `composeResources/`; Android app: `res/` and `AndroidManifest.xml` at the module root.
- Android application modules (`androidApp`) set their own dirs in the `android {}` block (AGP source sets).

## Commands

Run from the specific build directory (each has its own `./gradlew`; the root one is `./gradlew` too and can address included builds, e.g. `./gradlew :chessk-backend:...` is not guaranteed — prefer `cd`).

```bash
# Backend
cd chessk-backend && ./gradlew bootRun
cd chessk-backend && ./gradlew test
cd chessk-backend && ./gradlew test --tests "com.techullurgy.chessk.unittests.RoomTest"

# Frontend (shared module)
cd chessk-frontend && ./gradlew :shared:jvmTest
cd chessk-frontend && ./gradlew :shared:testAndroidHostTest   # Robolectric + Roborazzi screenshot tests
```

Frontend tests in `shared/test` run on the JVM (`:shared:jvmTest`): Mokkery 3.7.0 (needs Kotlin 2.5+) mocks `ChessKApi`/`GameConnection`, and Compose UI tests use `runComposeUiTest` with `mainClock.autoAdvance = false` (the screens have infinite animations). Run Gradle with `LC_ALL=C.UTF-8` or test reports fail. `chessk-common` has protocol tests (`cd chessk-common && ./gradlew jvmTest`). `EndToEndSmokeTest` (jvmTest) plays a full game through the real client stack when `CHESSK_E2E_URL=http://localhost:8080` points at a running backend; otherwise it is a no-op. Older frontend tests use TestBalloon (not plain JUnit/kotlin.test discovery); backend tests mix JUnit5 (Spring) and TestBalloon, with MockK. Android host-test task names depend on the AGP KMP plugin — check `./gradlew :shared:tasks` if unsure.

## Partial builds: `settings.local.properties`

Optional, gitignored files (`*.local.properties`) narrow what Gradle loads, so a run for one target needs only its own SDK:

- repo root `settings.local.properties`: `builds=backend` (any of `frontend`, `backend`, `common`; `chessk-common` is always added). Only matters when running from the root composite build.
- `chessk-frontend/settings.local.properties`: `modules=desktopApp` (any of `androidApp`, `desktopApp`, `shared`; dependencies are added automatically from `project(":x")` in each module's `build.gradle.kts`). When `:androidApp` is not in the build, `shared` drops its Android target, so no Android SDK is needed.
- `-Pchessk.builds=…` / `-Pchessk.modules=…` do the same for one run without a file. Copy `settings.local.properties.example` (root and `chessk-frontend/`) to start. No file means everything is built.
- CI: the Android job uses no local file (it builds everything and previews); the desktop (`.deb`, `.msi`, `.dmg`) and iOS jobs in `android-previews-draft-release.yml` write a file with just their module.

## Architecture

**Protocol (`chessk-common`)**: Polymorphic events in `events/client_to_server` (`EnterRoomHandshake`, `CellSelection`, `PieceMove`, `ResetSelection`, `Disconnected`) and `events/server_to_client` (`GameStarted`, `GameUpdate`, `SelectionResult`, `ResetSelectionDone`, `TimerUpdate`), serialized with kotlinx.serialization through `baseEventJson` (`BaseEventsJson.kt`). Adding or changing an event means updating this module, the backend handler, and the frontend `GameViewModel`.

**Backend** (`com.techullurgy.chessk`):
- `controllers/RoomController` — HTTP endpoints to create/join rooms.
- `websockets/GameWebsocketHandler` — single `/game` WebSocket endpoint. Decodes `ClientToServerBaseEvent`, looks up the `Room` in `GameServer`, and dispatches. Outbound messages go through `MessageNotifier` (a flow of `clientId -> message`), which the handler collects (buffered) and writes to the matching session in its `connections` map.
- `domain/` — the chess engine and state: `GameServer` (room registry), `Room` (players, selection/move flow, timers), `Game`/`BoardState`/`EncodedBoardState`/`GamePiece` (rules, legal-move validation incl. castling and en passant, check/mate/stalemate/draw, promotion, resignation), `GameEndResult`.
- State is in-memory; there is no database.

**Frontend** (`chessk-frontend/shared`, package `com.techullurgy.chesskapp`): MVVM with Navigation3 (`Navigation.kt`, `App.kt`).
- `screens/{auth_screen,start_screen,game_screen}`; `game_screen` has `GameViewModel`, UI models (`UiBoard`, `UiPiece`, `UiTurn`, `GameState`), and adaptive layouts per device class (phone portrait/landscape, tablet, desktop) selected via `LocalDeviceType`.
- `core/data/remote` — `http/` (Ktor client wrappers, `NetworkConfig` holds base URLs) and `websockets/` (`AppWebSocketManager` over `KtorWebSocket`) that consume the shared event types.
- `core/data/store` — in-memory `SessionStore` plus a platform `KeyValueStorage` (installed via `AppGraph.install`) for persistent login. `AppGraph.api` (`ChessKApi`) and `AppGraph.connectionFactory` (`GameConnection`) are the two external surfaces; tests replace them with Mokkery mocks.

**Server-authoritative game**: all rules live in the backend `Room`/`Game`. The client sends only `CellTap(roomId, index)` / `Resign` and `GameViewModel` mirrors server events (`GameStarted`, `GameUpdate` incl. sorted `cutPieces` and `whiteMaterialLead`, `SelectionResult`, `ResetSelectionDone`, `TimerUpdate`) into `GameState`.
- `core/theme`, `components/` — app design system.

**Build logic**: `chessk-frontend/build-logic/conventions` provides the `kmpConvention { ... }` DSL (targets, compose, ktor, navigation3, koin, room, TestBalloon, etc.) used in module `build.gradle.kts` files. Change target/dependency wiring there rather than in individual modules.
