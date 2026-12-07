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

## Toolchain & Build Commands

Current project configuration (`build.gradle`, `app/build.gradle`, `settings.gradle`):
- **AGP**: `8.2.0` | **Kotlin**: `1.9.20`
- **SDK**: `compileSdk 34`, `targetSdk 34`, `minSdk 21`
- **JVM compatibility**: `1.8` (use JDK 17 to run AGP 8.2 builds)

Standard Gradle commands (via Gradle Wrapper):
- `./gradlew assembleDebug` — Build debug APK.
- `./gradlew test` — Run JVM unit tests.
- `./gradlew lint` — Run Android Lint checks.
- `./gradlew assembleRelease` — Build release artifact (requires local signing config).

## Secrets & Git Hygiene Policy

- Never commit secrets, API keys, tokens, `local.properties`, `secrets.properties`, or release keystores (`*.jks`, `*.keystore`).
- Store credentials in environment variables or a local gitignored `secrets.properties`.
- Maintain a non-secret `secrets.properties.example` when new keys are introduced.
- Keep `.gitignore` updated (`secrets.properties`, `local.properties`, `.gradle/`, `build/`, `*.jks`, `*.keystore`) before committing or pushing.
- Rotate any accidentally exposed credential immediately and clean Git history before publishing.

## Quality Gates Before Push to GitHub

Before Antigravity merges to `dev`/`main` or publishes to GitHub:
- `./gradlew assembleDebug` completes without errors.
- `./gradlew test` passes with zero failures.
- `./gradlew lint` passes with zero errors.
- Feature and bug-fix changes include accompanying tests.
- No untracked secrets or unreviewed artifacts are staged.

## Bootstrap Checklist (Current Repo Gaps)

Before automated CI/QA and GitHub publishing can run on this workspace, the following baseline items still need to be added/configured:
- Initialize Git (`git init`), add `.gitignore`, and configure the GitHub remote repository.
- Generate and commit the Gradle Wrapper (`./gradlew` and `gradle/wrapper/`).
- Add `app/proguard-rules.pro` (referenced in `app/build.gradle`).
- Add unit-test dependencies (`junit`, etc.) in `app/build.gradle` and create `app/src/test/`.
