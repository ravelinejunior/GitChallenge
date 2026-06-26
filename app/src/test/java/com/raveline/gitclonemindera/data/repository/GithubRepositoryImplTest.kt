package com.raveline.gitclonemindera.data.repository

import com.google.common.truth.Truth.assertThat
import com.raveline.gitclonemindera.core.result.AppError
import com.raveline.gitclonemindera.core.result.AppResult
import com.raveline.gitclonemindera.data.local.RepoDao
import com.raveline.gitclonemindera.data.local.entity.RepoEntity
import com.raveline.gitclonemindera.data.remote.GithubApi
import com.raveline.gitclonemindera.data.remote.dto.OwnerDto
import com.raveline.gitclonemindera.data.remote.dto.RepoDto
import com.raveline.gitclonemindera.data.remote.dto.SearchResponseDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException
import java.time.Instant

class GithubRepositoryImplTest {

    private val api = mockk<GithubApi>()
    private val dao = mockk<RepoDao>(relaxed = true)

    private val repository = GithubRepositoryImpl(
        api = api,
        dao = dao,
        ioDispatcher = Dispatchers.Unconfined,
    )

    @Test
    fun `refresh maps dto and replaces cache on success`() = runTest {
        // Given
        val sampleDto = createRepoDto(name = "compose", stargazersCount = 42)
        coEvery { api.searchRepositories(any(), any(), any(), any(), any()) } returns
            SearchResponseDto(items = listOf(sampleDto))
        
        val captured = slot<List<RepoEntity>>()
        coEvery { dao.replaceAll(capture(captured)) } returns Unit

        // When
        val result = repository.refresh(language = "kotlin")

        // Then
        assertThat(result).isInstanceOf(AppResult.Success::class.java)
        assertThat(captured.captured).hasSize(1)
        assertThat(captured.captured.first().name).isEqualTo("compose")
        assertThat(captured.captured.first().stars).isEqualTo(42)
    }

    @Test
    fun `refresh uses language query when language provided`() = runTest {
        // Given
        val query = slot<String>()
        coEvery { api.searchRepositories(capture(query), any(), any(), any(), any()) } returns
            SearchResponseDto(items = emptyList())

        // When
        repository.refresh(language = "rust")

        // Then
        assertThat(query.captured).isEqualTo("language:rust")
    }

    @Test
    fun `refresh returns Network error on IOException and does not touch cache`() = runTest {
        // Given
        coEvery { api.searchRepositories(any(), any(), any(), any(), any()) } throws IOException()

        // When
        val result = repository.refresh(language = null)

        // Then
        assertThat(result).isInstanceOf(AppResult.Failure::class.java)
        assertThat((result as AppResult.Failure).error).isEqualTo(AppError.Network)
        coVerify(exactly = 0) { dao.replaceAll(any()) }
    }

    @Test
    fun `refresh maps 403 to RateLimited`() = runTest {
        // Given
        val httpException = mockk<HttpException>(relaxed = true)
        coEvery { httpException.code() } returns 403
        coEvery { api.searchRepositories(any(), any(), any(), any(), any()) } throws httpException

        // When
        val result = repository.refresh(language = null)

        // Then
        assertThat(result).isInstanceOf(AppResult.Failure::class.java)
        assertThat((result as AppResult.Failure).error).isEqualTo(AppError.RateLimited)
    }

    @Test
    fun `refresh uses the popular-repos default query when language is blank`() = runTest {
        // Given
        val query = slot<String>()
        coEvery { api.searchRepositories(capture(query), any(), any(), any(), any()) } returns
            SearchResponseDto(items = emptyList())

        // When
        repository.refresh(language = "   ")

        // Then
        assertThat(query.captured).isEqualTo("stars:>10000")
    }

    @Test
    fun `refresh maps other HTTP errors to Server`() = runTest {
        // Given
        val httpException = mockk<HttpException>(relaxed = true)
        coEvery { httpException.code() } returns 500
        coEvery { api.searchRepositories(any(), any(), any(), any(), any()) } throws httpException

        // When
        val result = repository.refresh(language = null)

        // Then
        assertThat((result as AppResult.Failure).error).isEqualTo(AppError.Server)
    }

    @Test
    fun `refresh maps unexpected exceptions to Unknown`() = runTest {
        // Given
        coEvery { api.searchRepositories(any(), any(), any(), any(), any()) } throws
            IllegalStateException("boom")

        // When
        val result = repository.refresh(language = null)

        // Then
        assertThat((result as AppResult.Failure).error).isEqualTo(AppError.Unknown)
    }

    @Test
    fun `observeRepositories maps cached entities to domain`() = runTest {
        // Given
        every { dao.observeAll() } returns flowOf(listOf(createRepoEntity(name = "compose")))

        // When
        val repositories = repository.observeRepositories().first()

        // Then
        assertThat(repositories).hasSize(1)
        assertThat(repositories.first().name).isEqualTo("compose")
    }

    @Test
    fun `observeRepository maps a single cached entity to domain`() = runTest {
        // Given
        every { dao.observeById(7L) } returns flowOf(createRepoEntity(id = 7L, name = "ktor"))

        // When
        val repo = repository.observeRepository(7L).first()

        // Then
        assertThat(repo?.id).isEqualTo(7L)
        assertThat(repo?.name).isEqualTo("ktor")
    }

    // region Helpers/Fixtures
    private fun createRepoEntity(
        id: Long = 1L,
        name: String = "repo",
    ) = RepoEntity(
        id = id,
        name = name,
        fullName = "owner/$name",
        description = "desc",
        ownerLogin = "owner",
        ownerAvatarUrl = "https://avatar",
        language = "Kotlin",
        stars = 0,
        forks = 0,
        watchers = 0,
        openIssues = 0,
        updatedAtEpochMillis = null,
        htmlUrl = "https://github.com/owner/$name",
    )

    private fun createRepoDto(
        id: Long = 1L,
        name: String = "repo",
        fullName: String = "owner/repo",
        description: String? = "desc",
        owner: OwnerDto = OwnerDto(login = "owner", avatarUrl = "https://avatar"),
        language: String? = "Kotlin",
        stargazersCount: Int = 0,
        forksCount: Int = 0,
        watchersCount: Int = 0,
        openIssuesCount: Int = 0,
        updatedAt: Instant? = Instant.parse("2026-01-01T00:00:00Z"),
        htmlUrl: String = "https://github.com/owner/repo"
    ) = RepoDto(
        id = id,
        name = name,
        fullName = fullName,
        description = description,
        owner = owner,
        language = language,
        stargazersCount = stargazersCount,
        forksCount = forksCount,
        watchersCount = watchersCount,
        openIssuesCount = openIssuesCount,
        updatedAt = updatedAt,
        htmlUrl = htmlUrl
    )
    // endregion
}
