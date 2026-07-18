# NeuralBurn

**Train your brain. Break your streak.**

A brain-training Android game. Study a dataset **once**, then face progressively
harder, trickier, psychologically-engaging questions that test whether you truly
*understood* — not just memorized. Short bursts, instant feedback, streaks, and a
constant "just one more round" pull.

> Built with Kotlin + Jetpack Compose (Material 3), Clean Architecture, Hilt,
> Room, Coroutines/Flow, and type-safe Compose Navigation. Fully offline.

---

## Table of contents

1. [The core loop](#the-core-loop)
2. [Architecture](#architecture)
3. [Module / package map](#module--package-map)
4. [Key systems](#key-systems)
5. [Tech stack](#tech-stack)
6. [Getting started](#getting-started)
7. [Testing](#testing)
8. [Design / theming](#design--theming)
9. [Known limitations & notes](#known-limitations--notes)
10. [Phase 2 / Phase 3 upgrade path](#phase-2--phase-3-upgrade-path)

---

## The core loop

```
Home ──▶ Study (75s, swipe cards, no going back) ──▶ Quiz (8 × 20s, combos, DDA)
  ▲                                                         │
  └────────────── Result (score roll-up, stars) ◀──────────┘
                         │
                    "Next round" pulls a fresh dataset (rotation) and loops
```

- **Study phase** — a swipeable card deck, one item per card, forward-only, with a
  draining timer that turns red as time runs out. A `3·2·1` countdown drops you
  straight into the quiz. The dataset is never shown again this session.
- **Quiz phase** — one question per screen, 20s each. Answer cards flash
  green/red, a combo multiplier climbs `1x → 1.5x → 2x → 3x`, haptics fire, a
  pulse ring confirms correct answers and a shake punishes wrong ones.
- **Result** — animated slot-machine score roll-up, 1–3 stars, a per-question
  review, and an always-tempting **Next round** CTA.

---

## Architecture

Clean Architecture with a strict dependency rule (**presentation → domain ← data**):

```
┌─────────────────────────────────────────────────────────────┐
│ presentation/   Compose screens, ViewModels, UiState, nav    │
│                 (depends on domain only)                     │
├─────────────────────────────────────────────────────────────┤
│ domain/         Pure Kotlin: models, repository interfaces,  │
│                 use cases, question generation               │
│                 (no Android, no framework deps)              │
├─────────────────────────────────────────────────────────────┤
│ data/           Room entities/DAOs/DB, mappers, seed data,   │
│                 repository implementations                   │
│                 (implements domain interfaces)               │
├─────────────────────────────────────────────────────────────┤
│ core/           Theme, DI modules, utils (Clock, Haptics…)   │
└─────────────────────────────────────────────────────────────┘
```

- **State management** — every screen exposes an immutable `UiState` **sealed
  interface** via `StateFlow`; no raw mutable state leaks to the UI. One-shot
  navigation effects use `Channel`/`receiveAsFlow`.
- **DI** — Hilt wires DAOs, repositories (via `@Binds`), and singletons
  (`Clock`, `DispatcherProvider`). Repositories are the **only** swap point for
  Phase 2 cloud sources.
- **Testability** — `Clock` and `DispatcherProvider` are injected abstractions so
  streak/rotation/timing logic is fully deterministic in unit tests.

---

## Module / package map

```
com.neuralburn
├── MainActivity / MainViewModel / NeuralBurnApp
├── core
│   ├── di            AppModule, DatabaseModule, RepositoryModule
│   ├── ui.theme      Color, Type (Google Fonts), Theme (+ unlockable themes), Shape
│   └── util          Clock, DispatcherProvider, DateUtils, Haptics
├── data
│   ├── local         entities, daos, Converters, NeuralBurnDatabase (+ migration scaffold)
│   ├── mapper        entity ⇄ domain mappers
│   ├── seed          SeedData (spec datasets + authored questions)
│   └── repository    Dataset/Session/UserProfile repository impls (rotation lives here)
├── domain
│   ├── model         Dataset, Question, UserSession, UserProfile, Scoring, Stats, GameConstants…
│   ├── generation    QuestionSynthesizer (trick-question generator)
│   ├── repository    DatasetRepository, SessionRepository, UserProfileRepository
│   └── usecase       GetNextDataset, GenerateRound, SubmitAnswer, CalculateScore,
│                     AdaptDifficulty (DDA), UpdateStreak, CompleteRound, GetUserStats…
└── presentation
    ├── navigation    Routes, NeuralBurnNavHost (bottom nav + transitions)
    ├── components    GlowButton, TimerBar, AnswerOptionCard, ComboBadge, StarRating,
    │                 RollingNumber, StreakBadge, CategoryChip, FlipCard, Effects (shake/pulse)
    ├── home / study / quiz / result / progress / profile   (Screen + ViewModel + UiState each)
```

---

## Key systems

### Dynamic Difficulty Adaptation (DDA)
`AdaptDifficultyUseCase` recalculates difficulty after every **3** questions based
on window accuracy **and** response speed:

| Condition | Action |
|---|---|
| accuracy ≥ 85% | ramp up a tier |
| accuracy ≥ 66% **and** fast (≤ ½ the clock) | ramp up a tier |
| accuracy ≤ 45% | ease down a tier |
| otherwise | hold |

Tiers: `Warm-Up → Focused → Sharp → Ruthless → NeuralBurn`. The active tier feeds
both the difficulty bonus in scoring and the on-screen badge.

### Scoring (`CalculateScoreUseCase`)
`points = (100 base + speedBonus + difficultyBonus) × comboMultiplier`
- **speedBonus** up to +50, decaying across the first 5 seconds.
- **difficultyBonus** +10 per tier above Warm-Up.
- **combo** climbs `1x → 1.5x → 2x → 3x` (capped); a wrong answer scores 0 and
  resets the combo.

### Streak system (`UpdateStreakUseCase`)
Daily streak with **shields** (earned every 7 days, protect a single missed day),
milestones `[3, 7, 14, 30, 60, 100]`, and cosmetic theme unlocks (`Inferno` at 30,
`Aurora` at 60).

### Rotation (`DatasetRepositoryImpl`)
Tracks the last 5 shown datasets **per category** (`shown_datasets` table). The
next-dataset query excludes recent ones; once a category is exhausted the history
resets — and even then it won't show the same set twice in a row.

### Question generation (`GenerateRoundUseCase` + `QuestionSynthesizer`)
Authored "anchor" questions are combined with questions **synthesised from the
study items** (negation, distractor, inference, fill-blank, sequence, true/false
with non-obvious answers) and selected to target the design quotas
(≥30% negation, ≥20% distractor, ≥15% inference). Quotas are best-effort on small
datasets. Generation is seedable for deterministic tests.

---

## Tech stack

| Concern | Choice |
|---|---|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose + Material 3 |
| Architecture | Clean Architecture (presentation/domain/data/core) |
| State | ViewModel + StateFlow + sealed `UiState` |
| DI | Hilt |
| Persistence | Room (+ TypeConverters, migration scaffold, schema export) |
| Async | Coroutines + Flow |
| Serialization | kotlinx.serialization (JSON columns) |
| Navigation | Navigation Compose (bottom nav + animated transitions) |
| Fonts | Google Fonts downloadable API (Space Grotesk / DM Sans) with system fallback |
| Charts | Compose Canvas (see [notes](#known-limitations--notes)) |
| Testing | JUnit4 + MockK + Turbine + coroutines-test |
| Build | Gradle KTS + version catalog (`gradle/libs.versions.toml`) |
| SDK | min 26, target/compile 35 |

---

## Getting started

### Prerequisites
- **Android Studio** Ladybug (2024.2) or newer — bundles a compatible JDK 17,
  Gradle, and the Android SDK.
- Android SDK Platform **35** + build tools.

### Open & run
1. Open the `NeuralBurn/` folder in Android Studio (`File ▸ Open`).
2. Let Gradle sync (it will download the Gradle 8.11 wrapper distribution and all
   dependencies).
3. Run the `app` configuration on an emulator/device (API 26+).

> **No JDK/SDK on this machine?** This repo is the *source project*. The Gradle
> **wrapper JAR** is not committed (it's a binary). Android Studio regenerates it
> automatically on open; from a CLI with Gradle installed you can run
> `gradle wrapper` once to materialize `gradlew`/`gradlew.bat`.

### First launch
The database is **seeded on first launch** with the three datasets from the spec
(*The Rule of Three*, *Number Illusions*, *Memory Grid Alpha*) and their authored
questions. Everything runs offline.

---

## Testing

Pure-logic use cases are covered by fast JVM unit tests:

```bash
./gradlew test          # all unit tests
./gradlew testDebugUnitTest
```

| Test | Covers |
|---|---|
| `CalculateScoreUseCaseTest` | base/speed/difficulty points, combo ladder, reset |
| `AdaptDifficultyUseCaseTest` | DDA promote/hold/demote + tier clamping |
| `UpdateStreakUseCaseTest` | increments, shields, resets, milestone unlocks |
| `DatasetRotationTest` | no-repeat rotation, fairness, single-dataset edge |
| `GenerateRoundUseCaseTest` | round size, well-formedness, trick variety, determinism |
| `GetUserStatsUseCaseTest` | dashboard aggregation (Turbine flow test) |

Test doubles (in-memory DAOs, `FixedClock`, `TestDispatcherProvider`) live in
`src/test/java/com/neuralburn/util/TestDoubles.kt`.

---

## Design / theming

- **Dark-first.** Deep navy base `#0A0E1A`, card surfaces `#141929`, electric cyan
  accent `#00F5FF`, acid-yellow combo accent, pure-white text. (`core/ui/theme/Color.kt`)
- **Type.** Space Grotesk (headings) + DM Sans (body) via the Google Fonts
  downloadable API, each with a system-font fallback so text always renders.
- **Motion.** Card flip on reveal, shake on wrong, pulse ring on correct, tension
  progress fill, bouncing/glowing streak counter, slot-machine score roll-up,
  slide-up screen transitions. (`presentation/components/`)
- **Unlockable themes.** `Inferno Mode` (30-day streak) and `Aurora` (60-day)
  re-skin the whole app via `AppTheme` + a `CompositionLocal` palette.

---

## Known limitations & notes

- **Google Fonts certificates** — `app/src/main/res/values/font_certs.xml`
  contains **placeholder** cert values so the project compiles. Replace them with
  the official Play-Services certs (link is in that file) for downloadable fonts
  to resolve at runtime. The UI degrades gracefully to system fonts until then.
- **Charts** — the spec called for **Vico**. To keep the project buildable without
  pinning a fast-moving chart library's beta Compose API, the Progress screen uses
  self-contained Compose **Canvas** charts (`presentation/progress/Charts.kt`:
  weekly bar chart, category donut, activity heatmap). The Vico catalog entry is
  retained and the weekly bar chart is isolated behind `WeeklyAccuracyChart(...)`
  for a one-component swap — see the commented dependency in `app/build.gradle.kts`.
- **Synthesised questions are not persisted**, so the Result screen's answer
  review shows full text for *authored* questions and a compact correctness row
  for generated ones.
- **Gradle wrapper JAR** is intentionally not committed (binary); see
  [Getting started](#getting-started).

---

## Phase 2 / Phase 3 upgrade path

The codebase is structured so cloud features slot in **behind existing
interfaces** without touching the domain or UI.

### Phase 2 — cloud-ready
- **Swap repositories**, not callers. Implement `DatasetRepository` /
  `UserProfileRepository` / `SessionRepository` against **Firestore** and rebind
  them in `core/di/RepositoryModule.kt` (one line each).
- **Firebase Auth** (Google Sign-In) for cross-device sync; the single-row
  `UserProfile` becomes a per-account document.
- **Remote datasets** with local Room cache + offline fallback.
- **Firebase Remote Config** to tune `GameConstants` (difficulty curves, combo
  ladder) and A/B test without an app update.
- Networking permission (`INTERNET`) is already declared.

### Phase 3 — growth
- User-submitted datasets (moderated).
- **Daily Challenge** — a server-pushed dataset at midnight.
- Multiplayer head-to-head (same dataset, race to finish).
- Push notifications for streak reminders / daily challenges.
- Premium theme packs (cosmetic only — no pay-to-win).

---

_Generated as a complete, Android-Studio-ready source project._
