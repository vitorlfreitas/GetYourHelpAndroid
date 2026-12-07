# Architecture

GetYourHelp is a single-activity Android app written in Kotlin with Jetpack Compose. It follows MVVM: composable screens show state that ViewModels expose as `StateFlow`, and the ViewModels call a repository and a few small services. There is no server code implemented. Instead we are using BaaS Firebase: Firebase Authentication to handle accounts, Cloud Firestore to store data, and the Firestore security rules to protect agains changes.

## Packages

| Package                       | Contents                                                                                                                          |
| ----------------------------- | --------------------------------------------------------------------------------------------------------------------------------- |
| _root_                        | `GetYourHelpApplication`, `AppViewModel`, `MainActivity`, `AppViewModel`                                                          |
| `data/`                       | `Models.kt` (domain classes), `MarketplaceRepository` (all Firebase access code), `ErrorMessages.kt`, `SettingsStore` (DataStore) |
| `data/local/`                 | `AppDatabase`, `TaskDraftStore`                                                                                                   |
| `auth/`                       | `GoogleSignInHelper` (Credential Manager)                                                                                         |
| `location/`                   | `LocationService` (GPS and geocoding), `OsmGeocoder` (fallback), `MapsIntent.kt`, `Distance.kt`                                   |
| `validation/`                 | `TaskValidator`, `AuthValidator`, `ChatValidator`, `ProfileValidator`                                                             |
| `ui/`                         | `GetYourHelpApp` (root composable), `UserMessenger` (message queue), `Formatting.kt`                                              |
| `ui/navigation/`              | `Routes.kt`, `MainScaffold` (bottom bar), `AppNavHost` (routes to screens)                                                        |
| `ui/theme/`, `ui/components/` | Colours, font and shapes; composables shared by several screens                                                                   |
| `ui/<feature>/`               | One folder per feature: `auth`, `browse`, `create`, `mytasks`, `taskdetail`, `chat`, `wallet`, `profile`                          |

## Classes

The ViewModels and the services each of them uses:

```mermaid
classDiagram
    direction TB
    class AppViewModel {
        +state: StateFlow~MarketplaceState~
        +messages: StateFlow~List~UserMessage~~
        +myLocation: StateFlow~Coordinates?~
        +theme: StateFlow~ThemePreference?~
        +signIn(email, password)
        +register(name, email, password)
        +signInWithGoogle(idToken)
        +sendPasswordReset(email)
        +signOut()
        +refreshLocation(userInitiated)
        +savePersonalInfo(name, phone, address, onSaved)
        +changePassword(current, new, onChanged)
        +updateCategories(categories, onSaved)
        +setTheme(theme)
        +refreshPayments()
        +markPayment(payment)
    }
    class TaskFormViewModel {
        +state: StateFlow~TaskFormState~
        +useCurrentLocation()
        +saveDraft(input)
        +discardDraft()
        +submit(owner, input)
    }
    class TaskDetailViewModel {
        +state: StateFlow~TaskDetailState~
        +applyForTask(helper, method, message)
        +withdraw()
        +accept(application)
        +decline(application)
        +cancelTask()
        +markWorkDone()
        +confirmCompleted()
        +markWorkNotFinished()
        +report(user, reason, details)
        +review(user, rating, comment)
    }
    class ChatViewModel {
        +state: StateFlow~ChatState~
        +send(sender, text)
    }
    class MarketplaceRepository {
        +observeTasks() Flow~List~TaskItem~~
        +observeTask(taskId) Flow~TaskItem?~
        +createTask(task) String
        +acceptApplication(task, application)
        +sendMessage(taskId, sender, text)
        +submitReview(task, reviewer, rating, comment) ReviewRecord
    }
    class UserMessenger {
        +messages: StateFlow~List~UserMessage~~
        +show(text)
        +showError(text)
        +attempt(success, errorPrefix, action) Boolean
    }
    class LocationService {
        +myLocation: StateFlow~Coordinates?~
        +currentLocation() Coordinates?
        +areaName(point) String?
        +coordinatesOf(place) Coordinates?
    }
    class GoogleSignInHelper {
        +requestIdToken(activityContext) GoogleSignInResult
        +clearCredentialState()
    }
    class SettingsStore {
        +theme: StateFlow~ThemePreference?~
        +setTheme(value)
    }
    class TaskDraftStore {
        +load(ownerId) TaskDraft?
        +save(ownerId, input)
        +delete(ownerId)
    }

    AppViewModel --> MarketplaceRepository
    AppViewModel --> UserMessenger
    AppViewModel --> LocationService
    AppViewModel --> GoogleSignInHelper
    AppViewModel --> SettingsStore
    TaskFormViewModel --> MarketplaceRepository
    TaskFormViewModel --> LocationService
    TaskFormViewModel --> UserMessenger
    TaskFormViewModel --> TaskDraftStore
    TaskDetailViewModel --> MarketplaceRepository
    TaskDetailViewModel --> UserMessenger
    ChatViewModel --> MarketplaceRepository
    ChatViewModel --> UserMessenger
```

## Navigation

Routes are in [ui/navigation/Routes.kt](../app/src/main/java/com/vitorfreitas/getyourhelp/ui/navigation/Routes.kt). t

The compiler checks every destination and its arguments, [AppNavHost.kt](../app/src/main/java/com/vitorfreitas/getyourhelp/ui/navigation/AppNavHost.kt) connects each route to its screen.

```mermaid
flowchart TB
    start(["App starts"]) --> signedIn{"Signed in?"}
    signedIn -->|no| login["Login screen"]
    signedIn -->|yes| browse
    login -->|"sign in, register or Google"| browse
    subgraph tabs["Bottom navigation tabs"]
        browse["BrowseRoute"]
        mytasks["MyTasksRoute"]
        wallet["WalletRoute"]
        profile["ProfileRoute"]
    end
    subgraph taskScreens["Task screens"]
        create["CreateTaskRoute"]
        detail["TaskDetailRoute(taskId)"]
        edit["EditTaskRoute(taskId)"]
        chat["ChatRoute(taskId)"]
    end
    subgraph profilePages["Profile pages"]
        personal["PersonalInfoRoute"]
        password["ChangePasswordRoute"]
        interests["InterestsRoute"]
        reviews["ReviewsRoute"]
    end
    browse -->|"Post a task"| create
    mytasks -->|"Post a task (no open tasks)"| create
    browse -->|"tap a task"| detail
    mytasks -->|"tap a task"| detail
    create -->|"published"| detail
    detail -->|"Edit task"| edit
    detail -->|"Message, Chat or View chat"| chat
    profile --> personal & password & interests & reviews
```