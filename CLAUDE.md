# CLAUDE.md — project conventions for AI agents

Guidance for any AI agent (Claude Code) working in this repository.

## What this is

Github Explorer — a single-module Android app (Kotlin + Jetpack Compose) that browses
public GitHub repositories. Package root: `com.raveline.gitclonemindera`.

## Architecture (do not break these boundaries)

MVVM + Repository pattern, organised by layer:

- `core/` — `AppResult`/`AppError`, Hilt DI modules, dispatcher qualifier. No Android UI.
- `data/` — `remote` (Retrofit `GithubApi` + `@Serializable` DTOs), `local` (Room
  entity/DAO/DB), `mapper` (DTO→Entity→Domain), `repository` (impl).
- `domain/` — framework-free `Repository` model + `GithubRepository` interface. **The UI
  depends only on `domain`, never on `data`.**
- `ui/` — Compose screens, ViewModels, immutable `UiState`s, type-safe navigation,
  reusable components.

### Rules

- **Room is the single source of truth.** UI observes the cache as a `Flow`. Only
  `GithubRepository.refresh()` hits the network and it replaces the cache.
- **No exceptions leak into the UI** — repositories return `AppResult<T>`; the ViewModel
  maps `AppError` to string resources via `toMessageRes()`.
- **ViewModels expose a single `StateFlow<UiState>`** built with `stateIn(...)`; UI is
  stateless and driven by that state. Use `collectAsStateWithLifecycle()`.
- **Navigation is type-safe** — `@Serializable` `Destination` objects; arguments read via
  `SavedStateHandle.toRoute()` inside the ViewModel.
- **DI is Hilt**; inject the IO dispatcher via the `@IoDispatcher` qualifier (don't call
  `Dispatchers.IO` directly in repositories — keep it testable).
- **Strings** live in `res/values/strings.xml`, not hard-coded in Composables.

## Conventions

- Kotlin official style; prefer immutable `data class` state and pure mapper functions.
- Comments explain **why**, not what. Keep them sparse and meaningful.
- New dependencies go through `gradle/libs.versions.toml` (version catalog), never inline.

## Build & test

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

- minSdk 24 → `java.time` requires **core-library desugaring** (already enabled). Keep it.
- The GitHub API needs a `User-Agent` header and is rate-limited when unauthenticated;
  preserve the debounce on search and the dedicated rate-limit error path.

## Testing expectations

Logic-heavy code (repository, ViewModels, formatters) is covered by JVM unit tests using
**JUnit4 + MockK + Turbine** and a `MainDispatcherRule`. Add tests alongside new logic.
