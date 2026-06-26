# AI.md — where (and where not) AI was used

Short version: **the engineering is mine.** Architecture, boundaries, data-flow,
error model, threading and the trade-offs documented in the README are decisions I
made and own. AI was a typing assistant on two narrow, low-risk surfaces — **Compose
layout** and **test boilerplate** — always inside a contract I had already defined.

I'm writing this section because the brief asked for honesty about AI usage, and
because a reviewer should be able to tell the difference between "an agent generated a
project" and "an engineer used an agent to go faster on the boring parts." This is the
second one.

## What I designed and own (no AI judgement involved)

- **The architecture.** MVVM + Repository, single module organised by layer
  (`core` / `data` / `domain` / `ui`). The UI depends on `domain`, never on `data`.
- **Room as the single source of truth.** UI observes the cache as a `Flow`;
  `refresh()` is the only thing that touches the network and it replaces the cache.
  Offline-first falls out of this for free. This was a deliberate call, not a default.
- **The error boundary.** `AppResult<T>` / `AppError` so no transport exception ever
  reaches a ViewModel; the ViewModel maps `AppError` → string resource. The
  classification (`IOException` → Network, HTTP 403 → RateLimited, …) is mine.
- **The GitHub-specific decisions.** Mandatory `User-Agent`, the unauthenticated
  rate limit, the 350 ms search debounce, and using the Search API for both browsing
  (`stars:>10000`) and language filtering (`language:<lang>`). These come from knowing
  the API, not from a prompt.
- **Threading & testability.** IO dispatcher injected via an `@IoDispatcher`
  qualifier so nothing reaches for `Dispatchers.IO` directly. `stateIn(...)` for the
  single `StateFlow<UiState>` per screen.
- **minSdk 24 correctness.** `java.time` / `Instant.parse` needed core-library
  desugaring; I turned it on deliberately rather than ship a latent crash on API 24–25.

If you remove every line an AI touched, the application still stands up — the spine is
hand-built.

## Where AI actually helped (scoped, reviewed, line-by-line)

1. **Compose layout.** The repetitive UI scaffolding: grid cells, the details
   stat-rows, the loading / empty / error state composables, padding and `Modifier`
   chains. I specified the components, the state they render, and where strings come
   from (`strings.xml`, never hard-coded); the assistant filled in the Compose verbosity.
2. **Tests.** Setting up the MockK + Turbine + `MainDispatcherRule` boilerplate and the
   first happy-path cases. I decided **what** to assert — mapping correctness, query
   building, error classification, the ViewModel's load/refresh/error transitions — and
   reviewed every assertion. The coverage targets were mine; the typing was shared.

That's the whole footprint: **paint and plumbing fixtures, not the structure.**

## How I kept it on a leash

- The agent worked against [`CLAUDE.md`](CLAUDE.md), which encodes the architectural
  boundaries up front. It generated *into* those rules; it didn't get to invent them.
- Every file was read and understood before it stayed. Generated code that drifted from
  the pattern (or used a toolchain version that didn't resolve) was corrected by hand —
  e.g. Hilt and `compileSdk` were pinned to versions that actually built during sync.
- Commits were applied at the end with descriptive messages, after the design was set.

## The one-line summary for a reviewer

I used AI the way a senior uses a fast junior: hand it a clear contract and the tedious
parts, review everything, keep none of the judgement calls for it. The interesting
decisions in this repo are human; the boilerplate around them was accelerated.
