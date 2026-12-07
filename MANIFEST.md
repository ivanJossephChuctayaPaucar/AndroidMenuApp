# Collaboration Contract

This document defines the collaboration workflow between **Kilo Code**, **OpenCode**, and **Antigravity (agy)** for the **AndroidMenuApp** repository (Gradle project: `MenuLauncher`, package: `com.example.menulauncher`).

## Roles & Responsibilities

- **Kilo Code** — *Programming*: Primary implementation of Android features, UI, and application logic.
- **OpenCode** — *Programming & Scaffolding*: Feature implementation, project scaffolding, boilerplate, Gradle/test configuration, and unit/instrumentation test authoring.
- **Antigravity (agy)** — *Review, Fixes, QA & GitHub Publishing*: Reviews changes from Kilo Code and OpenCode, fixes bugs, lint/build issues, or policy violations, runs final QA, and publishes approved changes to GitHub.

### Coordination & Handoff

- Avoid concurrent edits to the same feature or file without explicit task split.
- Kilo Code and OpenCode implement changes on isolated `feature/*` or `fix/*` branches (or clearly scoped patches) and leave them ready for review.
- Antigravity reviews the diff, applies any needed corrections, runs the verification gates, merges, and handles all GitHub pushes/releases.

## Branching & Promotion Workflow

- `main` — Stable, releasable branch. Protected: only Antigravity merges/pushes to `main` after final QA.
- `dev` — Integration branch for the upcoming release.
- `feature/*` (and `fix/*`) — Short-lived branches cut from `dev`.

Flow:
1. Cut `feature/<topic>` or `fix/<topic>` from `dev`.
2. Kilo Code / OpenCode implement the change and accompanying tests.
3. Antigravity reviews, corrects any issues, and merges into `dev` once checks pass.
4. Antigravity performs final integration QA on `dev`, then merges and publishes to `main` (and tags releases on GitHub when applicable).

## Toolchain & Build Environment (GitHub Actions CI)

> **IMPORTANT**: The local development workspace runs on an Android device without JDK, Gradle, or the Android SDK installed. **Do NOT attempt to compile or run Gradle locally on the Android host.** All Android builds, unit tests, lint checks, and APK packaging run remotely in **GitHub Actions** ([`.github/workflows/android.yml`](.github/workflows/android.yml)).

Current project configuration (`build.gradle`, `app/build.gradle`, `settings.gradle`, `gradle.properties`):
- **AGP**: `8.2.0` | **Kotlin**: `1.9.20` | **Gradle (CI)**: `8.2`
- **SDK**: `compileSdk 34`, `targetSdk 34`, `minSdk 21`
- **JVM compatibility**: `1.8` (GitHub Actions runs JDK 17 for AGP 8.2 builds)
- **App version**: `1.3` (`versionCode 4`)

Standard CI Gradle tasks executed in GitHub Actions (`ubuntu-latest`):
- `gradle assembleDebug` (or `./gradlew assembleDebug` when wrapper is present) — Build debug APK (uploaded as `app-debug-apk` artifact).
- `gradle test` — Run JVM unit tests.
- `gradle lint` — Run Android Lint checks.
- On `v*` tags, a `release` job publishes the debug APK to a GitHub Release for direct download (personal sideloading; no Play Store release).

## Secrets & Git Hygiene Policy

- Never commit secrets, API keys, tokens, `local.properties`, `secrets.properties`, or release keystores (`*.jks`, `*.keystore`).
- Store credentials in environment variables or a local gitignored `secrets.properties`.
- Maintain a non-secret `secrets.properties.example` when new keys are introduced.
- Keep `.gitignore` updated (`secrets.properties`, `local.properties`, `.gradle/`, `build/`, `*.jks`, `*.keystore`) before committing or pushing.
- Rotate any accidentally exposed credential immediately and clean Git history before publishing.

## Quality Gates Before Merge to `main` / Release

Before Antigravity merges to `dev`/`main` or publishes a release on GitHub:
- The **Android CI** GitHub Actions workflow passes on the branch/PR:
  - `assembleDebug` completes without errors and produces `app-debug.apk`.
  - `test` passes with zero failures.
  - `lint` passes with zero errors.
- Feature and bug-fix changes include accompanying unit tests when applicable.
- No untracked secrets or unreviewed artifacts are staged.

## Bootstrap Status & Remaining Items

Completed:
- Git repository initialized (`main`), `.gitignore` configured, and GitHub remote `origin` (`ivanJossephChuctayaPaucar/AndroidMenuApp`) connected.
- GitHub Actions CI workflow added at `.github/workflows/android.yml` (runs `assembleDebug`, `test`, `lint`, and uploads `app-debug-apk`), now with `concurrency`, read-only default permissions, job timeouts, and a tag-triggered GitHub Release job.
- `android.useAndroidX=true` added to `gradle.properties`, `app/proguard-rules.pro` created, and launcher icon resource added.
- `junit` dependency and `MenuTargetsTest` cover candidate ordering, alias selection, and list integrity.
- When every component is blocked, the app falls back to the dialer code `*#*#4636#*#*` and logs each failed candidate with `Log.w` for `adb logcat` diagnostics.
- Static App Shortcuts (`RadioInfoAlias` / `TestingMenuAlias`) open the radio info or testing menu directly.

Remaining (optional):
- Commit the Gradle Wrapper (`./gradlew` and `gradle/wrapper/`) only if local builds become necessary; CI pins Gradle `8.2` via `gradle/actions/setup-gradle@v4`.
- Create the `dev` integration branch from `main` for feature work.
