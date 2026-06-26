package com.raveline.gitclonemindera.ui.repositories

import com.google.common.truth.Truth.assertThat
import com.raveline.gitclonemindera.core.result.AppError
import com.raveline.gitclonemindera.domain.model.Repository
import org.junit.Test
import java.time.Instant

/**
 * Locks the derived state machine that drives the repositories screen. Pure logic — no
 * Android, no coroutines — so the UI can stay a dumb function of this state.
 */
class RepositoriesUiStateTest {

    @Test
    fun `empty result shows the empty state and nothing else`() {
        val state = RepositoriesUiState()

        assertThat(state.hasContent).isFalse()
        assertThat(state.showEmpty).isTrue()
        assertThat(state.showFullScreenLoading).isFalse()
        assertThat(state.showFullScreenError).isFalse()
        assertThat(state.showInlineError).isFalse()
        assertThat(state.isSearching).isFalse()
    }

    @Test
    fun `initial loading without cache shows the full-screen loader`() {
        val state = RepositoriesUiState(isInitialLoading = true)

        assertThat(state.showFullScreenLoading).isTrue()
        assertThat(state.isSearching).isFalse()
        assertThat(state.showEmpty).isFalse()
    }

    @Test
    fun `loading on top of a cached list is an inline search, not a full-screen loader`() {
        val state = RepositoriesUiState(
            repositories = listOf(repository()),
            isInitialLoading = true,
        )

        assertThat(state.isSearching).isTrue()
        assertThat(state.showFullScreenLoading).isFalse()
    }

    @Test
    fun `error without content is a full-screen error`() {
        val state = RepositoriesUiState(error = AppError.Network)

        assertThat(state.showFullScreenError).isTrue()
        assertThat(state.showInlineError).isFalse()
        assertThat(state.showEmpty).isFalse()
    }

    @Test
    fun `error with content is an inline banner, list stays visible`() {
        val state = RepositoriesUiState(
            repositories = listOf(repository()),
            error = AppError.RateLimited,
        )

        assertThat(state.showInlineError).isTrue()
        assertThat(state.showFullScreenError).isFalse()
    }

    @Test
    fun `refreshing an empty list does not flash the empty state`() {
        val state = RepositoriesUiState(isRefreshing = true)

        assertThat(state.showEmpty).isFalse()
    }

    private fun repository(id: Long = 1L) = Repository(
        id = id,
        name = "repo",
        fullName = "owner/repo",
        description = "desc",
        ownerLogin = "owner",
        ownerAvatarUrl = "https://avatar",
        language = "Kotlin",
        stars = 0,
        forks = 0,
        watchers = 0,
        openIssues = 0,
        updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
        htmlUrl = "https://github.com/owner/repo",
    )
}
