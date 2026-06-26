# 🛰️ Github Explorer

> Point it at GitHub, get back a tidy two-column wall of repositories, tap one, learn
> everything about it — even on the subway with no signal.

A small, deliberately well-behaved Android app built with **Kotlin + Jetpack Compose**.
It browses public GitHub repos, lets you filter by language, and keeps working when the
network doesn't. No API key, no login, no nonsense.

| 🗂️ Repositories                                                                                    | 🔎 Details                                                                                    |
|-----------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------|
| Two-column grid: name, owner avatar, description. Language search up top, pull-to-refresh built in. | Stars, forks, watchers, open issues, language, last update — plus a one-tap _Open on GitHub_. |

## ✨ What it does

- **📚 The grid** — public repos in a two-column list (name, owner avatar, short blurb).
- **🔬 The details** — every stat that matters, an _Open on GitHub_ button, and an
  app-bar title that's the repo's own name (politely ellipsised when it gets greedy).
- **🌐 Search by language** — type `kotlin`, `rust`, `go`… the list re-filters. It waits
  350 ms before firing so it doesn't burn through GitHub's rate limit on every keystroke.
- **🪂 Pull-to-refresh** — the Material 3 way. Tug down, get fresh data.
- **🔌 Offline mode** — last fetched list (and every detail page) is served from a Room
  cache. Lose signal mid-flight and you keep the data plus a gentle "couldn't refresh"
  banner instead of an empty screen.
- **🚦 Honest states** — loading, empty, full-screen error-with-retry, and inline errors.
  The app always tells you what's going on.

## 🏃 Run it in 30 seconds

You'll need Android Studio (JDK 17+ comes bundled) and an emulator or device on **API 24+**.

```bash
./gradlew assembleDebug      # 🔨 build the debug APK
./gradlew installDebug       # 📲 build + drop it on a running emulator/device
./gradlew testDebugUnitTest  # ✅ run the JVM unit tests
```

…or just open the project in Android Studio and smash **Run**. No keys, no config.

> 🚦 **About rate limits:** unauthenticated GitHub allows ~60 search requests/hour. Hit
> the wall and the app says so plainly and keeps showing you the cached list. It never
> just dies on you.

## 🧱 How it's built

**MVVM + Repository**, one module, sliced by layer:

```
core/    🧰 Result wrapper (AppResult/AppError), DI modules, dispatcher qualifier
data/    🔧 remote (Retrofit API + DTOs), local (Room), mappers, repository impl
domain/  📜 Repository model + GithubRepository interface — the contract the UI trusts
ui/      🎨 Compose screens, ViewModels, UiStates, type-safe navigation, components
```

Data flows one way, and only one thing ever talks to the internet:

```
GithubApi (Retrofit) ──► RepositoryImpl ──► Room  (the single source of truth)
                                              │  Flow
                                              ▼
                          ViewModel (StateFlow<UiState>) ──► Compose screen
```

### 🧠 Decisions worth defending

- **🪨 Room is the single source of truth.** The UI only ever watches the cache as a
  `Flow`. `refresh()` is the _only_ network call, and it replaces the cache, which
  re-emits to everyone watching. Offline support and clean separation fall out for free —
  the details screen reads its repo by id, so it works with the radio off.
- **🔭 GitHub Search API for both browsing _and_ filtering.** It's the only
  unauthenticated way to get a _sortable_ list. Browsing asks for `stars:>10000` (the
  greatest hits); language search asks for `language:<lang>` — always sorted by stars.
- **🧯 `AppResult` / `AppError`** keep raw exceptions out of the ViewModel and map cleanly
  to user-facing messages: network / rate-limited / server / unknown.
- **🧭 Type-safe Navigation Compose** — `@Serializable` destinations, the details argument
  read via `SavedStateHandle.toRoute()`. No stringly-typed routes.
- **🧪 The plumbing** — Hilt for DI, kotlinx.serialization (no reflection), Coil 3 for
  avatars, and core-library desugaring so `java.time` behaves all the way down to API 24.

## 🛠️ Trade-offs (and what I'd do with another afternoon)

- **Full-list cache replacement** rather than per-query caching: dead simple and rock-solid
  for offline, but switching languages briefly shows the old list until the new fetch lands.
  A keyed cache — or Paging 3 with `RemoteMediator` — is the natural next step.
- **No pagination yet** — fixed `per_page=30`. Paging 3 + `RemoteMediator` would buy
  infinite scroll _and_ keep the offline cache.
- **Details come from cache**, not a fresh `/repos/{owner}/{repo}` call — an offline-first
  choice on purpose; a background refresh could sharpen the numbers.
- **More tests**: Compose UI tests and a Room DAO instrumented test were outside the time box.

## 🤖 About the AI usage

Built by a human; an AI helped with the **Compose layout** and **test boilerplate** only,
inside the architecture and scope I defined. The honest, detailed breakdown lives in
**[AI.md](AI.md)**, and the rules the agent had to follow are in **[CLAUDE.md](CLAUDE.md)**.

## 📓 Prompt logbook — how I actually drove the agent

The brief asks to see the prompts I fed the AI, because the prompts are the real
artefact: they show how I make decisions.

**1 · Lay the foundation before any feature.**

> "Android app to browse public GitHub repos. Stack: Kotlin + Compose, MVVM + Repository,
> Hilt, Retrofit, Room. Non-negotiable: **Room is the single source of truth**, the UI
> observes the cache as a `Flow`, only `refresh()` touches the network, and `ui` depends
> on `domain` — never on `data`. Propose the package structure (`core`/`data`/`domain`/`ui`)
> and walk me through the trade-offs _before_ writing code."

**2 · Solve the error model before the screens.**

> "Before any UI, give me the error boundary. A sealed `AppResult<T>` (Success/Error) and
> an `AppError` covering: no network, timeout, GitHub rate-limit, 404, unknown. No
> exception may ever reach the UI — repositories return `AppResult`; the ViewModel maps
> `AppError` to a `@StringRes` via `toMessageRes()`. Show me the sealed classes."

**3 · Pin down the three-layer data contract.**

> "Wire the repo-list flow: `@Serializable` DTO → Room entity → framework-free `domain`
> model. I want **pure**, individually testable mappers — one per transition. Never leak a
> DTO or entity outside `data`."

**4 · Make the source-of-truth rule concrete.**

> "Implement `GithubRepository`: UI always collects from Room as a `Flow`; `refresh()` is
> the only network call and it **replaces** the cache (no merge). Inject the IO dispatcher
> via `@IoDispatcher` — no direct `Dispatchers.IO`, it has to be testable. Justify how you
> handle a refresh that fails while a cache already exists."

**5 · One state object per screen.**

> "`RepositoriesViewModel` exposes a **single** `StateFlow<UiState>` built with `stateIn(...)`.
> `UiState` is an immutable `data class` modelling loading/empty/error/content explicitly —
> no loose booleans scattered around. The Composable stays stateless and uses
> `collectAsStateWithLifecycle()`."

**6 · Bake the GitHub constraints into the feature.**

> "Add language search. The unauthenticated API is rate-limited and needs a `User-Agent`
> header. Keep a ~350 ms **debounce** on the input so we don't burn the limit per
> keystroke, and give rate-limit its own error path, distinct from generic network error.
> Show me how you'd test the debounce without `Thread.sleep`."

**7 · Type-safe navigation, no stringly-typed routes.**

> "Set up Compose Navigation type-safe: `@Serializable` destinations, the details argument
> read via `SavedStateHandle.toRoute()` inside the ViewModel — not in the Composable.
> List → details, passing the repo id/owner."

**8 · Refactor as a diagnosis, not a rewrite.**

> "Look at my current `RepositoryImpl`. Before changing anything, point out where it breaks
> the project rules (SSOT, leaked exceptions, hardcoded dispatcher). Rank the problems by
> severity; _then_ propose the diff."

**9 · Tests as a first-class citizen, with real assertions.**

> "JVM tests for the search ViewModel: JUnit4 + MockK + Turbine + a `MainDispatcherRule`.
> Cover initial state, success, empty list, rate-limit, and cancellation when a new query
> arrives mid-debounce. I want assertions on the **sequence** of emitted states, not just
> the final one."

**10 · Decompose the UI into stateless pieces.**

> "Break the list screen into reusable, stateless Composables (`RepositoryCard`,
> `LoadingState`, `ErrorState`, `EmptyState`). No hard-coded strings — everything in
> `strings.xml`. A `@Preview` per state. No component fires its own side effect."

**11 · State the platform constraint explicitly.**

> "minSdk is 24 and I use `java.time` to format repo dates, so core-library desugaring
> must be on. Confirm the Gradle config and give me a pure, testable formatter for
> 'updated X days ago'."

**12 · Dependency discipline.**

> "Add Coil for avatars. Every dependency goes through the version catalog
> (`gradle/libs.versions.toml`), never inline in `build.gradle`. Show the catalog entry
> and the module usage."

**13 · Final self-review against the contract.**

> "Self-review everything we built against the project rules: Room SSOT, UI depends only on
> `domain`, zero leaked exceptions, single state per ViewModel, type-safe navigation,
> externalised strings. List each rule ✅/❌ with the file that proves it."
