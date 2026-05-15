# Immurge

**Immurge** (*immerging urges*) is a minimalist Android app for **interrupting compulsive urges** and reinforcing identity through structured, in-the-moment behavioral conditioning. Everything stays on-device.

## Problem

When an urge hits, willpower alone rarely works. Without a clear pause, labeling triggers, and reconnecting to who you want to be, the same loop repeats: trigger → escalation → regret. Generic blockers do not teach you *why* it happened or help you build a different response.

Immurge targets that gap: a **fast, guided ritual** at the moment of urge, plus **local history** so you can see patterns over days and weeks.

## Product & workflow

### Three-panel home

Swipe horizontally between three focused surfaces:

| Panel | Role |
|-------|------|
| **Side** | Practical guide, identity prompts, and date-scoped journal tabs |
| **Main** | Monthly calendar, daily timeline, and the central **URGE** action |
| **Journal** | Full-screen journaling editor |

### URGE flow (core loop)

Tap the red **URGE** FAB to start a step-by-step flow:

1. **Breathing** — pause and regulate before acting
2. **Feeling** — rate how you feel right now
3. **Trigger** — boredom, low energy, stress, or custom triggers (with intensity)
4. **Distraction** — short joke or math challenge to break automatic thinking
5. **Journaling** — what you were doing and what you were avoiding
6. **Identity** — three reflection questions (e.g. what you want to build, who you want to be)
7. **Save** — persists urge event, mood, and identity answers to local storage

Completed sessions appear on the **calendar** and in the **daily timeline** for the selected date.

### Data & privacy

- All data stored locally with **Room**
- No account, no cloud sync in the current version

## Tech stack

- **Kotlin** + **Jetpack Compose** (Material 3, dark theme)
- **Clean Architecture** — `data` / `domain` / `ui`
- **Hilt**, **ViewModel**, **Room**, **Coroutines**

## Requirements

- Android Studio (recent stable)
- **minSdk** 24 · **targetSdk** 35
- JDK 11+

## Getting started

```bash
git clone https://github.com/mr-arpg/Immurge.git
cd Immurge
```

Open the project in Android Studio, sync Gradle, and run on a device or emulator.

```bash
./gradlew :app:assembleDebug
```

## Project structure

```
app/src/main/java/com/example/emurge/
├── data/          # Room entities, DAOs, repository implementations
├── domain/        # Models and repository interfaces
├── di/            # Hilt modules
└── ui/
    ├── main/      # Calendar, side panel, journaling editor
    ├── urge/      # URGE flow screens and ViewModel
    ├── journaling/
    └── theme/     # ImmurgeTheme (Material 3 dark)
```

## License

Private / personal use unless a license file is added.

---

*Immerging urges through awareness, pause, and identity — not shame.*
