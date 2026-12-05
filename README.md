# GiftHandler

**GiftHandler** is a full-stack mobile application for managing events and gift-related occasions. Users can register an account, log in, create events with notes, view their event list, and explore individual event details.

> **Note:** This repository serves as the main project repository for **GiftHandler** (Android Frontend). The backend API lives in the companion `GiftHandler-backend` repository.

---

## Overall Project Overview

GiftHandler follows a client–server architecture:

- **Frontend (This Repo):** Native Android app built with **Kotlin** and **Jetpack Compose** (Material 3), communicating with the backend over HTTPS using **OkHttp** and **Kotlin Coroutines**.
- **Backend (`GiftHandler-backend`):** RESTful API built with **Node.js** and **Express**, backed by **MongoDB** for storing user accounts and event records.

### Key Features

- **User Authentication:** Register a new account (username, password, name, phone) and log in.
- **Event Management:** Create new events with a name and note.
- **Event Browsing:** View a list of all events associated with the logged-in user and open any event to inspect its details.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Mobile App** | Kotlin, Jetpack Compose, Material 3 |
| **Networking** | OkHttp (`4.12.0`), Kotlin Coroutines (`1.7.3`) |
| **Backend API** | Node.js, Express (`5.x`) |
| **Database** | MongoDB |

---

## Frontend Structure

The Android Studio project is located inside the `Gift Handler/` directory:

```text
GiftHandler-Frontend/
└── Gift Handler/
    ├── app/
    │   ├── build.gradle.kts          # App-level Gradle config (minSdk 24, targetSdk 36)
    │   └── src/main/java/com/example/gifthandler/
    │       ├── MainActivity.kt       # Compose UI screens & navigation
    │       ├── AtlasApi.kt           # OkHttp REST client for backend API
    │       └── ui/theme/             # Material 3 theme, colors, and typography
    ├── build.gradle.kts
    └── settings.gradle.kts
```

### Screens (`MainActivity.kt`)

- `LoginScreen` — User sign-in
- `RegisterScreen` — New account registration
- `EventListScreen` — Displays the user's events
- `CreateEventScreen` — Form to create a new event
- `EventDetailScreen` — Displays the selected event's name and note

---

## Getting Started (Frontend)

### Prerequisites

- **Android Studio** (latest stable version)
- **JDK 11** or higher
- Android SDK (API 24+ / target API 36)

### Setup & Run

1. Open **Android Studio** and select **Open**.
2. Navigate to and select the `GiftHandler-Frontend/Gift Handler` folder.
3. Let Gradle sync the project dependencies.
4. *(Optional)* To point the app to a local backend instead of the deployed Render URL, update `BASE_URL` in `app/src/main/java/com/example/gifthandler/AtlasApi.kt`:
   ```kotlin
   private const val BASE_URL = "http://10.0.2.2:3000" // Android Emulator -> localhost:3000
   ```
5. Run the app on an Android Emulator or physical device.
