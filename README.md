# EventFriend 🎭🤝

EventFriend is a modern Android application that allows users to discover new events, participate in them, and meet people with similar interests.

## 🚀 Features

The application includes the following core features:

*   **Onboarding & Splash:** Welcoming screens for new users.
*   **Auth (Login/Register):** Secure authentication and registration mechanisms.
*   **Feed & Home:** Main discovery feed for current events.
*   **Event Management:** Detailed event views and management options.
*   **Search:** Search functionality for events and users.
*   **Profile:** User profiles and personal settings.
*   **Notifications:** Real-time push notifications.

## 🛠 Tech Stack

The project is developed following Modern Android Development (MAD) standards:

*   **Language:** [Kotlin](https://kotlinlang.org/)
*   **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Declarative UI)
*   **Architecture:** Clean Architecture (Domain, Data, Core, Feature layers)
*   **Dependency Injection:** [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
*   **Networking:** [Retrofit](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/)
*   **Database:** [Room](https://developer.android.com/training/data-storage/room) (Local persistence)
*   **Navigation:** Jetpack Compose Navigation
*   **Image Loading:** [Coil](https://coil-kt.github.io/coil/)
*   **Data Persistence:** [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) (Preferences)
*   **Async Programming:** Coroutines & Flow

## 🏗 Project Structure

The project uses a layered architecture for maintainability:

```
com.hazalakkaya.eventfriend/
├── core/           # Common components, utils, and navigation logic
├── data/           # Repository implementations, API services, and DB
├── domain/         # Business logic, UseCases, and Domain Models
├── feature/        # Screen-specific UI components and ViewModels
└── MainActivity.kt # Main entry point of the application
```

## ⚙️ Installation

1. Clone this repository.
2. Open the project with Android Studio (Ladybug or a newer version).
3. Wait for the Gradle synchronization to complete.
4. The application is configured to connect to a backend service at `http://10.0.2.2:8080/` (Localhost) for development.

---
*Developed by Hazal Akkaya.*
