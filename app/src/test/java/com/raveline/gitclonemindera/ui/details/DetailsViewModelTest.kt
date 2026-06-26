package com.raveline.gitclonemindera.ui.details

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.raveline.gitclonemindera.domain.model.Repository
import com.raveline.gitclonemindera.domain.repository.GithubRepository
import com.raveline.gitclonemindera.util.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class DetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<GithubRepository>()
    private val repoFlow = MutableStateFlow<Repository?>(null)

    @Test
    fun `initial state is loading`() = runTest(mainDispatcherRule.testDispatcher) {
        // When
        val viewModel = createViewModel()

        // Then
        assertThat(viewModel.uiState.value).isEqualTo(DetailsUiState.Loading)
    }

    @Test
    fun `when repository is found, state is updated to Success`() = runTest(mainDispatcherRule.testDispatcher) {
        // Given
        val viewModel = createViewModel()
        val sampleRepo = createRepository(id = 1L, name = "compose")
        
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(DetailsUiState.Loading)
            
            // When
            repoFlow.value = sampleRepo

            // Then
            assertThat(awaitItem()).isEqualTo(DetailsUiState.Success(sampleRepo))
        }
    }

    @Test
    fun `when repository is not found, state reflects Empty`() = runTest(mainDispatcherRule.testDispatcher) {
        // Given
        val viewModel = createViewModel()
        
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(DetailsUiState.Loading)
            
            // When
            repoFlow.value = null

            // Then
            assertThat(awaitItem()).isEqualTo(DetailsUiState.Empty)
        }
    }

    @Test
    fun `throws when repoId missing in SavedStateHandle`() = runTest(mainDispatcherRule.testDispatcher) {
        // Given
        val savedStateHandle = SavedStateHandle()
        every { repository.observeRepository(any()) } returns repoFlow

        // When/Then
        assertThrows(IllegalArgumentException::class.java) {
            DetailsViewModel(savedStateHandle, repository)
        }
    }

    // region Helpers/Fixtures
    private fun createViewModel(repoId: Long = 1L): DetailsViewModel {
        val savedStateHandle = SavedStateHandle(mapOf("repoId" to repoId))
        every { repository.observeRepository(repoId) } returns repoFlow
        return DetailsViewModel(savedStateHandle, repository)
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
