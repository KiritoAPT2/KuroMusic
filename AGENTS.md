# KuroMusic: instructions for AI coding agents

This file is the single source of truth for AI tools working in this repository. Read it before
changing anything. If a rule here conflicts with a tool's default behavior, this file wins.

KuroMusic is a GPLv3 Android music client built with Kotlin, Jetpack Compose and Compose
Multiplatform. It has Google Play (`prod`), development (`dev`) and FOSS (`foss`) variants. The FOSS
variant is the one published to IzzyOnDroid and F-Droid.

## Non-negotiables

- Keep KuroMusic's GPLv3 license, copyright notices and source-code credits intact. Do not remove
  the BitChord, TeamAnimax or other acknowledgements from `README.md`, `LICENSE` or the app.
  BitChord's GPLv3 source code is the base of this project; that credit is not optional.
- Do not add paywalls, ads, subscriptions, license keys, trials or premium-only features.
- Do not commit secrets. `local.properties`, `keystore.properties`, `*.keystore`, Last.fm keys,
  tokens and signing material must stay out of the repository.
- Do not add new authentication bypasses, credential scraping, token extraction or paywall
  circumvention. Preserve the existing credential handling and never log tokens or cookies.
- Do not change `applicationId`, signing, version numbers, release tags, CI workflows, store
  metadata or F-Droid/Izzy configuration without explicit approval.
- Do not force-push, delete published tags or rewrite shared history.
- Do not claim audio or hardware behavior that was not actually verified. Telemetry is not proof of
  physical output. Keep source metadata, decoder format, DSP format, AudioTrack, AudioFlinger/HAL,
  advertised capability and the external endpoint separate.
- Do not add Apple SF Symbols. The existing SF Symbols dependency and glyphs are a known licensing
  risk; use Material icons or original assets for new work.

## Licensing, provenance and references

KuroMusic is GPLv3. New dependencies and copied code must be compatible with that license. Evaluate
necessity, binary size and licensing before adding a dependency.

KuroMusic is a derivative of BitChord. BitChord's GPLv3 source code is the base of this project. Keep
that credit visible in `README.md` and preserve it in forks and redistributions. If you touch the
in-app About screen, store metadata or release notes, keep the same credit there.

Any third-party code or assets must keep their notices and attribution.

## Repository layout

- `app/` - Android application: Compose UI, playback services, downloads, auth, data sources,
  widgets, Wear, addons and native audio integration.
- `shared/` - Kotlin Multiplatform models, network clients and playback logic. `commonMain` must
  stay free of Android and Compose dependencies; Android and desktop code lives in `jvmSharedMain`.
- `sharedUi/` - Compose Multiplatform UI shared by Android and desktop. Resources live under
  `sharedUi/src/commonMain/composeResources/`.
- `backend/` - optional Go Listen Together server.
- `native/` - CMake/native audio components, FFmpeg, analyzer, loopmix and ONNX Runtime sources.
- `fastlane/` - store metadata and screenshots.
- `docs/` - focused notes such as `LYRICS_TRANSLATION.md`.

Keep the existing separation of UI, domain logic, playback and data. Do not move code between
modules or add dependencies just to make a change easier.

## Build and test commands

Run Gradle from the repository root.

Windows:

```powershell
.\gradlew.bat assembleDevDebug
.\gradlew.bat testDevDebugUnitTest
```

Unix:

```bash
./gradlew assembleDevDebug
./gradlew testDevDebugUnitTest
```

Run one test:

```bash
./gradlew testDevDebugUnitTest --tests "com.kuromusic.playback.audio.DirectAudioStreamingRegressionTest"
```

Release builds:

```bash
./gradlew :app:assembleProdRelease
./gradlew :app:assembleFossRelease
```

There is no dedicated ktlint, detekt or spotless task configured in this repository. Do not claim
that one ran. Compile and run the relevant tests before saying a change is done.

## Build traps

- The root `build.gradle.kts` overrides D8/R8 to `8.13.23`. Do not remove it. The version bundled
  with AGP miscompiles `NowPlayingScreen` in debug builds and causes an ART `VerifyError`.
- `compileSdk = 37` is required by InnerTubeX. `targetSdk` stays at 36 and `minSdk` at 26 unless the
  change explicitly requires otherwise.
- `kuroVersionCode` and `kuroVersionName` live in the root `build.gradle.kts`. The Wear app shares
  them. `kuroBetaSuffix` must be blank for a real release.
- `:app` is only included when an Android SDK is available. Do not force-include it on a desktop-only
  setup.
- `dev` and `prod` use `src/gms`; `foss` must not depend on Google Play Services or the self-updater.
- Release builds are minified with R8. Do not add broad keep rules or disable shrinking without a
  specific reason.

## Code and testing conventions

- Follow idiomatic Kotlin and the surrounding code. Match existing naming, formatting and Compose
  patterns; do not mass-reformat or refactor unrelated code.
- Keep diffs small and focused on the request.
- Add unit tests for new logic, fixes and edge cases. Android tests live in `app/src/test/java/`;
  shared tests live in `shared/src/commonTest` or `shared/src/jvmTest`; UI tests live in
  `sharedUi/src/jvmTest`.
- New dependencies must be necessary, small enough, GPLv3-compatible and documented if they affect
  licensing.
- UI strings belong in the Compose resource files under `sharedUi/src/commonMain/composeResources/`.
  Do not edit translations blindly; run the locale tests after changing strings.
- Preserve existing behavior unless the task explicitly asks to change it.

## Workflow

1. Read `README.md`, `CONTRIBUTING.md`, `SECURITY.md` and the relevant source before editing.
2. Search for the real function, setting or resource. Do not invent APIs, files or commands.
3. Make the smallest change that solves the problem.
4. Run the relevant compile and test commands. Report the exact command and any failure.
5. Explain in Spanish what changed, why, and what could break. Avoid jargon without a short
   explanation.

Ask for clarification when a request would require changing the hard rules above or when the correct
behavior is unclear. Do not silently make a destructive or broad change.

## Git and releases

- Commit subjects are short, imperative and in English, using conventional prefixes such as
  `feat(player):`, `fix(playback):`, `docs:` or `chore(i18n):`.
- Commit bodies use Spanish prefixed with `ES:`.
- Keep commits small, incremental and logically ordered.
- Do not commit, push or open a pull request unless the user explicitly asks.
- Base contribution work on the active development or version branch, not automatically on `main`.
- Do not edit release notes, store listings or F-Droid metadata without approval.
