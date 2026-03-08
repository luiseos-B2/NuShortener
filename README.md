# NuShortener

A modern, reactive URL-shortening Android app. I built it as a production-style codebase that demonstrates clear layer boundaries, testable business logic, and a single-screen flow that can be extended without refactoring the core. The user enters a URL, taps shorten, and sees the result in an in-memory list of recently shortened URLs, with clipboard copy and clear feedback for validation errors and for generic operation failures (e.g. network or server). The recent list is in-memory only—no persistence—which keeps the scope tight and the architecture easy to reason about.

---

## Architectural Decisions (The "Why")

I implemented **Clean Architecture with MVVM** at the presentation layer. My goal was to decouple business logic from frameworks and infrastructure so that the domain stays testable on the JVM and stable when the API or UI changes.

### Domain Layer

I centralized **all input validation** in `ValidateUrlUseCase`. The ViewModel does not perform `isBlank()` or format checks; it only calls the use case and maps its result to UI state. That choice gives me:

- **High testability:** Validation rules are pure Kotlin and covered by focused unit tests.
- **Domain integrity:** A single place defines what “valid” means (empty, malformed, or valid with formatted URL). The domain layer stays free of Android and network dependencies; only the mapper has a pragmatic DTO import so the repository can produce domain models without the data layer owning the shape of `ShortenedUrl`.

The domain exposes a sealed `ValidationResult`: `Valid(formattedUrl)`, `EmptyUrl`, and `InvalidUrl`. Infrastructure failures (e.g. network) are **not** part of validation—they are handled in the repository/use-case pipeline and surfaced as a generic `showError` flag in the UI. I deliberately separated “error de preenchimento” (validation) from “erro de execução” (network/API) so the UX and tests stay clear.

### Presentation Layer

I built the UI reactively with **Jetpack Compose** and **StateFlow**. One ViewModel (`HomeViewModel`) holds a single state (`HomeUiState`), exposes it as a `StateFlow`, and processes a sealed set of events (`HomeUiEvent`) by delegating to use cases and updating state immutably via `MutableStateFlow.update { }`. The UI collects state with `collectAsState()` and never holds business logic; it only maps state and error types to strings and handles side effects (clipboard, Snackbar). This gives predictable state management and makes state transitions easy to test with Turbine.

### Data Layer

I used the **Repository Pattern** for clean data abstraction. The domain defines `UrlRepository`; the data layer implements it with `UrlRepositoryImpl`, which coordinates a remote data source (Retrofit) and an in-memory data source for recent URLs. The ViewModel and use cases depend only on the interface. DTOs and API details stay inside the data layer; the repository maps to domain models (via `ShortenUrlMapper`) and returns `Result<ShortenedUrl>` so failures propagate without leaking implementation details.

---

## Tech Stack & Build Optimization

| Component        | Choice              | Rationale |
|-----------------|---------------------|-----------|
| Language        | Kotlin 2.1.0        | K2 compiler for better performance and type inference. |
| Annotation proc.| **KSP** (Kotlin Symbol Processing) | I moved away from Kapt to KSP to significantly reduce build times and improve annotation-processing efficiency. The project uses KSP for Hilt; no Kapt remains. |
| DI              | Hilt (Dagger) 2.51.x | Scalable, type-safe dependency injection with minimal boilerplate. Plugins and compiler are applied via Version Catalog; Hilt and KSP are declared at root with `apply false` for consistent class loading. |
| UI              | Jetpack Compose + Material 3 | Declarative UI with a single Compose BOM for version alignment. |
| Async           | Coroutines & Flow   | `viewModelScope`, suspend functions, and `StateFlow` power the asynchronous execution model. Use cases and repository use suspend where needed; state updates are atomic via `_state.update { }`. |
| Networking      | Retrofit + OkHttp + Gson | REST client with logging in debug and 60s timeouts. API base URL is configured in `NetworkConfig`. |
| AGP             | 8.12.0              | Kept at 8.12 for IDE compatibility; single-module structure. |

Build configuration lives in `gradle/libs.versions.toml` (Version Catalog). I avoided multi-module for the current feature set; layer separation is enforced by packages (`domain`, `data`, `ui`, `di`) so that modularization can be introduced later without rewriting business logic.

---

## Error Handling Strategy

I implemented **granular error handling** with a clear split:

- **Validation errors (input):** Handled entirely by `ValidateUrlUseCase`. It returns `ValidationResult.EmptyUrl` or `ValidationResult.InvalidUrl` for empty/malformed input. The ViewModel maps these to `InputValidationError` and sets `inputError` in state; the UI shows the corresponding string resource (e.g. “Please enter a URL”, “Invalid URL”). No network call is made when validation fails.
- **Infrastructure failures (network/API):** The repository and `ShortenUrlUseCase` return `Result.failure(Throwable)`. The ViewModel does not treat this as validation; it sets `showError = true` and the UI shows a single generic message (“Something went wrong, try again later.”). I kept one generic message for all operation failures to avoid scope creep; the pipeline can be extended later with typed errors if needed.

This separation keeps validation testable in isolation and ensures a resilient UX: the user sees field-level errors for bad input and a generic snackbar for connectivity or server issues.

---

## Quality Assurance

I designed the test suite to reflect a **test-first** mindset: business rules and state transitions are covered before relying on UI or device.

- **Use Cases:** `ValidateUrlUseCaseTest` covers EmptyUrl, InvalidUrl, and Valid (with formatting). `ShortenUrlUseCaseTest` and repository/data-source tests verify success and failure propagation. No Android or network in domain tests.
- **ViewModel:** `HomeViewModelTest` mocks all three use cases and asserts state transitions: initial state, URL change, validation errors (empty URL, invalid URL), shorten success (loading on/off, history update, input cleared), and **repository failure** (e.g. network)—ensuring that when `ShortenUrlUseCase` returns `Result.failure`, the ViewModel sets `showError = true` and does not set `inputError`. Coroutines are driven with `StandardTestDispatcher` and Turbine for deterministic flows.
- **UI:** Robolectric-based Compose tests (`HomeScreenRobolectricTest`) and instrumented tests (`HomeScreenTest`) share a `FakeUrlRepository` and the same scenarios (happy path, validation errors, network error, loading, copy snackbar). Semantic tags and a small test API keep assertions stable.

Test dependencies are grouped in the Version Catalog (`unit-test`, `android-test`, `androidx-test-compose`) for consistency.

---

## Build & Setup

**Prerequisites:** JDK 17, Android SDK (compileSdk 36), Gradle wrapper (8.9).

**Configure API base URL:** Set the shorten API base URL in `NetworkConfig` (or switch to `BuildConfig` / `local.properties` for environments).

**Run the app:**

```bash
./gradlew :app:installDebug
```

Or open the project in Android Studio, sync Gradle, and run the `app` configuration on an emulator or device (minSdk 24).

**Run tests:**

```bash
# Unit tests (JVM, including Robolectric UI tests)
./gradlew :app:testDebugUnitTest

# Instrumented tests (device/emulator)
./gradlew :app:connectedDebugAndroidTest
```

**Static analysis:**

```bash
./gradlew :app:lintDebug
```

Lint reports (XML/HTML) are under `app/build/reports/`. The build is configured with `abortOnError`, `warningsAsErrors`, and `checkAllWarnings` so that violations fail the build.

---

## Project Structure

I organized the code by **layer** inside the single `app` module:

```
app/src/main/java/com/example/nushortener/
├── data/           # Remote API, in-memory store, repository implementation
├── di/              # Hilt modules
├── domain/          # Use cases, repository interface, models, URL validation/formatting
├── ui/              # Compose screens, ViewModel, state, theme, mappers
├── MainActivity.kt
└── NuShortenerApplication.kt
```

Dependencies point inward: UI → domain ← data. The domain defines contracts; the data layer implements them and hides DTOs. Test packages mirror `main` and add test-only types (e.g. `FakeUrlRepository`, `BaseRobolectricComposeTest`).

---

## Architecture Overview

**Data flow:** UI → ViewModel → use cases → repository. State flows back via a single `StateFlow<HomeUiState>`.

![Architecture Diagram](docs/architecture-diagram.png)

```mermaid
graph TD
    subgraph UI
        HomeScreen
        HomeViewModel
    end
    subgraph Domain
        ShortenUrlUseCase
        GetRecentUrlsUseCase
        ValidateUrlUseCase
        UrlRepository[UrlRepository interface]
        ShortenedUrl
        ValidationResult
    end
    subgraph Data
        UrlRepositoryImpl
        ShortenUrlDataSource[ShortenUrlDataSource interface]
        UrlShortenerApi
        UrlMemoryDataSource[UrlMemoryDataSource interface]
        UrlMemoryDataSourceImpl
        ShortenUrlMapper
    end
    HomeScreen --> HomeViewModel
    HomeViewModel --> ShortenUrlUseCase
    HomeViewModel --> GetRecentUrlsUseCase
    HomeViewModel --> ValidateUrlUseCase
    ShortenUrlUseCase --> UrlRepository
    GetRecentUrlsUseCase --> UrlRepository
    UrlRepositoryImpl --> UrlRepository
    UrlRepositoryImpl --> ShortenUrlDataSource
    UrlRepositoryImpl --> UrlMemoryDataSource
    ShortenUrlMapper --> ShortenedUrl
```

**Sequence (shorten flow):** User action → `onEvent(OnShortenClicked)` → `validateUrlUseCase` → on success, `shortenUrlUseCase` → repository → remote DS / memory DS → `Result` back → ViewModel updates state → UI recomposes.

![Sequence Diagram](docs/sequence-diagram.png)

```mermaid
sequenceDiagram
    participant User
    participant HomeScreen
    participant HomeViewModel
    participant UseCase
    participant Repository
    participant RemoteDS
    participant MemoryDS
    User->>HomeScreen: Input / Click
    HomeScreen->>HomeViewModel: onEvent(HomeUiEvent)
    HomeViewModel->>UseCase: invoke()
    UseCase->>Repository: shortenUrl()
    Repository->>RemoteDS: shortenUrl()
    RemoteDS-->>Repository: Result<DTO>
    Repository->>Repository: map to domain, save
    Repository->>MemoryDS: save(ShortenedUrl)
    Repository-->>UseCase: Result<ShortenedUrl>
    UseCase-->>HomeViewModel: result
    HomeViewModel->>HomeViewModel: _state.update { ... }
    HomeViewModel-->>HomeScreen: StateFlow emission
    HomeScreen->>User: Recomposition
```

---

## Trade-offs & Evolution

- **Single module:** Boundaries are enforced by package and dependency direction. Multi-module would improve incremental builds and enforce boundaries at compile time; I deferred it until the feature set justifies the overhead.
- **Generic operation error:** One message for all repository/network failures keeps the pipeline simple. Typed errors (e.g. network vs server) can be added later via a domain error type and UI mapping.
- **Result&lt;T&gt;:** I use Kotlin’s `Result` end-to-end for shorten operations instead of a custom sealed result. For the current scope, a single “failure” path is enough.
- **ShortenUrlMapper in domain:** The mapper lives under domain but accepts the response DTO from the data layer so the repository can produce `ShortenedUrl` without the data layer owning the domain shape. A pragmatic exception to strict layer rules.

Possible next steps without changing the core architecture: add Room (or another local store) for recent URLs behind the existing repository contract; introduce typed domain errors and map them in the ViewModel; run unit tests and lint in CI on every PR; and, when the product grows, split into Gradle modules (`:domain`, `:data`, `:feature-home`, etc.) while keeping the same dependency direction and patterns.
