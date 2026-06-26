package com.raveline.gitclonemindera.ui.repositories

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.raveline.gitclonemindera.core.result.AppError
import com.raveline.gitclonemindera.core.result.AppResult
import com.raveline.gitclonemindera.domain.model.Repository
import com.raveline.gitclonemindera.domain.repository.GithubRepository
import com.raveline.gitclonemindera.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class RepositoriesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositoriesFlow = MutableStateFlow<List<Repository>>(emptyList())
    private val repository = mockk<GithubRepository>()

    @Test
    fun `initial load triggers refresh with no language and exposes cached repos`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // Given
            coEvery { repository.refresh(null) } returns AppResult.Success(Unit)
            val vm = createViewModel()

            vm.uiState.test {
                assertThat(awaitItem().isInitialLoading).isTrue()

                // When
                advanceUntilIdle()

                // Then
                val state = expectMostRecentItem()
                assertThat(state.isInitialLoading).isFalse()
                assertThat(state.error).isNull()
                coVerify { repository.refresh(null) }
            }
        }

    @Test
    fun `changing query refreshes with the typed language after debounce`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // Given
            coEvery { repository.refresh(any()) } returns AppResult.Success(Unit)
            val vm = createViewModel()

            vm.uiState.test {
                awaitItem() // Initial state

                // When
                vm.onQueryChange("kotlin")

                // Then
                coVerify(exactly = 0) { repository.refresh("kotlin") }

                // When
                advanceUntilIdle()

                // Then
                assertThat(expectMostRecentItem().query).isEqualTo("kotlin")
                coVerify { repository.refresh("kotlin") }
            }
        }

    @Test
    fun `failed refresh surfaces error when no content`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // Given
            coEvery { repository.refresh(any()) } returns AppResult.Failure(AppError.Network)
            val vm = createViewModel()

            vm.uiState.test {
                // When
                advanceUntilIdle()

                // Then
                val state = expectMostRecentItem()
                assertThat(state.error).isEqualTo(AppError.Network)
                assertThat(state.showFullScreenError).isTrue()
            }
        }

    @Test
    fun `transient search failure is silent while a list is visible`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // Given
            val sampleRepo = createRepository(id = 1L)
            repositoriesFlow.value = listOf(sampleRepo)
            coEvery { repository.refresh(any()) } returns AppResult.Failure(AppError.Network)
            val vm = createViewModel()

            vm.uiState.test {
                advanceUntilIdle()

                // When
                vm.onQueryChange("kotlin")
                advanceUntilIdle()

                // Then
                val state = expectMostRecentItem()
                assertThat(state.error).isNull()
                assertThat(state.repositories).hasSize(1)
            }
        }

    @Test
    fun `rate limit during search is surfaced while keeping the list visible`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // Given
            val sampleRepo = createRepository(id = 1L)
            repositoriesFlow.value = listOf(sampleRepo)
            coEvery { repository.refresh(any()) } returns AppResult.Failure(AppError.RateLimited)
            val vm = createViewModel()

            vm.uiState.test {
                advanceUntilIdle()

                // When
                vm.onQueryChange("kotlin")
                advanceUntilIdle()

                // Then — the user sees why the list stopped updating, list stays put
                val state = expectMostRecentItem()
                assertThat(state.error).isEqualTo(AppError.RateLimited)
                assertThat(state.showInlineError).isTrue()
                assertThat(state.repositories).hasSize(1)
            }
        }

    @Test
    fun `pull-to-refresh failure surfaces error even when content exists`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // Given
            val sampleRepo = createRepository(id = 1L)
            repositoriesFlow.value = listOf(sampleRepo)
            coEvery { repository.refresh(any()) } returns AppResult.Success(Unit)
            val vm = createViewModel()

            advanceUntilIdle()

            coEvery { repository.refresh(any()) } returns AppResult.Failure(AppError.RateLimited)

            vm.uiState.test {
                // When
                vm.onRefresh()
                advanceUntilIdle()

                // Then
                assertThat(expectMostRecentItem().error).isEqualTo(AppError.RateLimited)
            }
        }

    @Test
    fun `opening a repo flags it to spin and consuming clears the flag`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // Given
            coEvery { repository.refresh(any()) } returns AppResult.Success(Unit)
            val vm = createViewModel()
            advanceUntilIdle()

            vm.uiState.test {
                // When
                vm.onRepositoryOpened(42L)
                advanceUntilIdle()

                // Then
                assertThat(expectMostRecentItem().spinRepoId).isEqualTo(42L)

                // When
                vm.onSpinConsumed(42L)
                advanceUntilIdle()

                // Then
                assertThat(expectMostRecentItem().spinRepoId).isNull()
            }
        }

    @Test
    fun `consuming a different repo id does not clear the pending spin`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // Given
            coEvery { repository.refresh(any()) } returns AppResult.Success(Unit)
            val vm = createViewModel()
            advanceUntilIdle()

            vm.uiState.test {
                // When
                vm.onRepositoryOpened(42L)
                vm.onSpinConsumed(99L)
                advanceUntilIdle()

                // Then
                assertThat(expectMostRecentItem().spinRepoId).isEqualTo(42L)
            }
        }

    @Test
    fun `clearing query resets query state`() = runTest(mainDispatcherRule.testDispatcher) {
        // Given
        coEvery { repository.refresh(any()) } returns AppResult.Success(Unit)
        val vm = createViewModel()

        // When
        vm.onQueryChange("java")
        vm.onClearQuery()

        // Then
        vm.uiState.test {
            assertThat(expectMostRecentItem().query).isEmpty()
        }
    }

    // region Helpers/Fixtures
    private fun createViewModel(): RepositoriesViewModel {
        every { repository.observeRepositories() } returns repositoriesFlow
        return RepositoriesViewModel(repository)
    }

    private fun createRepository(
        id: Long = 1L,
        name: String = "repo",
        fullName: String = "owner/repo",
        description: String? = "desc",
        ownerLogin: String = "owner",
        ownerAvatarUrl: String = "https://avatar",
        language: String? = "Kotlin",
        stars: Int = 0,
        forks: Int = 0,
        watchers: Int = 0,
        openIssues: Int = 0,
        updatedAt: Instant? = Instant.parse("2026-01-01T00:00:00Z"),
        htmlUrl: String = "https://github.com/owner/repo"
    ) = Repository(
        id = id,
        name = name,
        fullName = fullName,
        description = description,
        ownerLogin = ownerLogin,
        ownerAvatarUrl = ownerAvatarUrl,
        language = language,
        stars = stars,
        forks = forks,
        watchers = watchers,
        openIssues = openIssues,
        updatedAt = updatedAt,
        htmlUrl = htmlUrl
    )
    // endregion
}
