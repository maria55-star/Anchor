# Anchor

An Android app that helps you notice how you feel and guides you through a short breathing exercise when stress rises. You name your state, do a guided breathing session, and keep a private journal on your phone.

It is **not a medical app** and does not give diagnoses.

> Work in progress. Pulse values in the app are **simulated** for now. A companion wearable (ESP32 + pulse sensor + vibration motor) is being designed and will be connected over Bluetooth in a later stage.


## Features

**Part 1: How you feel and breathing**
- [x] Check-in in 2 steps: pick a quadrant (energy x pleasantness), a precise word, then intensity (1-5) and an optional context note
- [x] Guided breathing session with a Lumi animation (4 s inhale, 6 s exhale)
- [ ] Vibration in the breathing rhythm (planned with the wearable band)
- [ ] Pulse measured before and after the exercise (needs the band; currently simulated)

**Part 2: Journal and history**
- [x] Journal with notes, intensity and date (create, read, update, delete)
- [ ] Chart with your evolution
- [ ] "What helped you most"

**Part 3: Support and settings**
- [x] Settings: day / night / follow phone, color palette, shape of the Lumi companion (saved on the phone)
- [x] All data stays on the phone (local database)
- [ ] Trusted people (save and contact them quickly)
- [ ] AI assistant

## How it is built

- **Kotlin** and **Jetpack Compose** for all screens
- **SQLite** (`SQLiteOpenHelper`) for the check-in journal
- **SharedPreferences** for settings
- **Coroutines** (`LaunchedEffect`, `Animatable`) for the breathing animation
- Screen navigation driven by a single state variable (`enum class Ecran`)

## Design documents

UML diagrams and the screen map are in the [`docs`](docs) folder:

- `states.png` - state diagram of the system
- `usecase_v2.png` - use case diagram
- `harta_ecranelor.png` - screen navigation map

## Authors

Buda Maria, Cristea Diana - group 1.2
