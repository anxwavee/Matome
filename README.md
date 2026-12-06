# Matome

**Matome** (まとめ, "summary / bringing together") is a student organizer for university.
It keeps your courses, tasks and deadlines in one place, so in a few seconds you can see what is due today,
what is coming this week, and how active you were in the last weeks.

- **APK:** [Releases](https://github.com/anxwavee/Matome/releases)
- **Demo video:** https://youtu.be/J_2_FQDf_s8

## Features

- Sign up, sign in and sign out (Firebase Auth), the session stays after a restart
- Tasks: create, edit, delete (with Undo), mark as done, deadlines, search and filters
- Courses: create, edit, delete, pick from a catalog loaded from a REST API
- Home: activity grid, courses with progress, tasks due today and this week
- Settings: light / dark / system theme, profile photo from the camera, delete account
- Works offline: Firestore cache for tasks and courses, Room cache for the catalog

## Screenshots

| Home | This week | All tasks | Task | Edit task | Settings | Home (dark) |
|---|---|---|---|---|---|---|
| ![](screenshots/home.png) | ![](screenshots/home-week.png) | ![](screenshots/tasks.png) | ![](screenshots/task-detail.png) | ![](screenshots/task-edit.png) | ![](screenshots/settings.png) | ![](screenshots/home-dark.png) |

## Setup

1. Open the project in Android Studio and let Gradle sync.
2. **Firebase:** `app/google-services.json` is included. To use your own project, add an Android app with package `com.example.matome`, put its `google-services.json` in `app/`, turn on **Email/Password** sign-in, create a **Firestore** database and paste the rules from [`firestore.rules`](firestore.rules).
3. **API:** no API key is needed. The catalog is [`api/courses.json`](api/courses.json), loaded from `https://raw.githubusercontent.com/anxwavee/Matome/main/api/`.
4. Run the `app` configuration.

## Libraries

Jetpack Compose, Material 3, Navigation Compose, ViewModel + StateFlow, Kotlin Coroutines and Flow, Koin, Retrofit + Gson + OkHttp, Room, DataStore, Firebase (Auth, Firestore, Cloud Messaging, Analytics), JUnit.

## Architecture

```mermaid
flowchart LR
    subgraph presentation
        UI[Composables] -- events --> VM[ViewModels]
        VM -- "StateFlow&lt;UiState&gt;" --> UI
    end
    subgraph domain
        UC[Use cases] --> RI[Repository interfaces]
    end
    subgraph data
        IMPL[Repository implementations] --> FS[(Firestore)]
        IMPL --> ROOM[(Room)]
        IMPL --> DS[(DataStore)]
        IMPL --> API[Retrofit]
    end
    VM --> UC
    VM --> RI
    IMPL -. implements .-> RI
    DI[di: Koin] -. provides .-> VM
```

```
app/src/main/java/com/example/matome/
├── MainActivity.kt, MatomeApp.kt
├── data/          local (Room), remote (Retrofit, DTOs), mapper, repository, push
├── di/            Koin modules
├── domain/        model, repository (interfaces), usecase
└── presentation/  auth, home, tasks, taskdetail, taskedit, course, courseedit,
                   settings, navigation, components, theme
```

## Requirements

| ID | Where |
|---|---|
| AR-1 | packages `presentation/`, `domain/`, `data/`, `di/` |
| AR-2 | `domain/` has no Android, Room, Retrofit or Firebase imports |
| AR-3 | `domain/repository/*` → `data/repository/*Impl.kt` |
| AR-5 | `presentation/*/*ViewModel.kt` |
| AR-6 | `presentation/*/*Screen.kt` |
| AR-7 | `di/*.kt`, `MatomeApp.kt` |
| AR-9 | `MainActivity.kt`, `presentation/MatomeRoot.kt` |
| FN-2 | `presentation/taskedit/`, `presentation/tasks/`, `presentation/taskdetail/` |
| FN-3 | `presentation/navigation/MatomeNavHost.kt` |
| FN-4 | `data/remote/MatomeApi.kt`, `di/NetworkModule.kt` |
| FN-5 | `presentation/components/StateViews.kt` |
| FN-6 | `data/local/CourseDao.kt`, `data/local/MatomeDatabase.kt` |
| FN-7 | `data/repository/SettingsRepositoryImpl.kt` |
| FN-9 | ViewModels, `rememberSaveable` in `TaskDetailScreen.kt` |
| FN-10 | ViewModels, `data/repository/CourseRepositoryImpl.kt` |
| FN-11 | `presentation/tasks/TasksViewModel.kt` |
| FN-12 | `presentation/settings/SettingsScreen.kt` |
| FN-13 | `data/repository/AuthRepositoryImpl.kt` |
| FN-14 | `data/repository/TaskRepositoryImpl.kt`, `firestore.rules` |
| UI-1, UI-2 | `presentation/*/*Screen.kt` |
| UI-3 | `presentation/theme/` |
| UI-10 | `presentation/*/*Screen.kt` (stateless screens) |
| CQ-1 | `presentation/*/*UiState.kt` |
| CQ-2 | no `!!` in the project |
