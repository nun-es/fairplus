# Minha Feira

An offline-first Android app for planning grocery trips, built for a real user: my mom.

She used to write her shopping list on paper. Every week the paper got lost, and she had to write the whole list again from scratch. **Minha Feira** ("My Grocery Run") keeps every list and lets her reuse a previous one in a few taps.

> The app's interface is in Brazilian Portuguese, because that is the language of its user.

## Features

- **Reuse past trips.** Repeat the last trip, or pick any trip from the history, choose which items to keep and adjust quantities before starting.
- **Smart suggestions.** While typing a product name, the app suggests items from previous trips, already filled with quantity and unit.
- **Quick add.** Unit shortcuts (`un`, `kg`, `L`, `dz`, `pacote`) plus a full list of other units.
- **Shopping mode.** Check items as purchased, see progress (`1 of 8 purchased`) and collapse the purchased section.
- **Safe completion.** When finishing a trip, the app warns about items not purchased yet and keeps them in the history.
- **Undo.** Deleting one item or the whole list can be undone from the snackbar.
- **No data loss.** Starting a new trip never overwrites a trip in progress.
- **Works offline.** All data is stored locally on the device.

## Tech stack

| Layer | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM (ViewModel + `StateFlow` + one-off events via `Channel`) |
| Persistence | Room 3 (SQLite) with auto-migrations and exported schemas |
| Async | Kotlin Coroutines and Flow |
| Tests | JUnit 4, Room in-memory DB, Compose UI tests |
| CI | GitHub Actions |

## Architecture

```
UI (Compose screens)
   │  observes StateFlow / sends user actions
   ▼
ProductViewModel ── validation, UI state, one-off events
   │
   ▼
ProductRepository ── business rules + transactions
   │
   ▼
Room DAOs ── products, shopping_trips, shopping_trip_items
```

- `ui/` contains the screens (`CurrentTripScreen`, `HistoryScreen`), reusable components and a small design system.
- `viewmodel/` exposes a single `ProductUiState` and a stream of events (snackbars, errors).
- `data/` holds the Room entities, DAOs and the repository.

### Data model

- `products`: the current shopping list.
- `shopping_trips`: one row per completed trip (`completedAt`).
- `shopping_trip_items`: a snapshot of each item in a completed trip, linked by a foreign key with `ON DELETE CASCADE`.

History items are a **snapshot**, not a reference to `products`. Editing the current list never changes a past trip.

### Transactions

Completing a trip runs inside a single write transaction: it creates the trip, copies the items to the history and clears the current list. Either everything is saved or nothing is. Starting a new trip from the history is also transactional and refuses to run if a trip is already in progress.

## Tests

| Type | File | What it covers |
| --- | --- | --- |
| Unit | `ProductInputValidationTest` | Quantity parsing (`1,5` and `1.5`), empty names, invalid values |
| Instrumented | `ProductDaoInstrumentedTest` | CRUD, persistence after reopening the DB, transactional completion/reuse, migration v1 → v2 |
| UI | `ShoppingListScreenTest` | Add, purchase, edit, delete, delete all, complete and reuse a trip, long lists |

```bash
# Unit tests (no device needed)
./gradlew testDebugUnitTest

# Instrumented and UI tests (needs an emulator or a connected device)
./gradlew connectedDebugAndroidTest
```

## Getting started

Requirements: Android Studio (latest stable), JDK 21 and Android SDK 36.

```bash
git clone https://github.com/nun-es/fairplus.git
cd fairplus
./gradlew assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. You can also open the project in Android Studio and run the `app` configuration.

## Roadmap

- Share a list with other family members
- Backup and restore the history
- Dark theme (the palette already exists)

## Author

Built by [Igor Nunes](https://github.com/nun-es).
