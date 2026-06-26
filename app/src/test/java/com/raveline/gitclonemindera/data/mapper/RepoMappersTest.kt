package com.raveline.gitclonemindera.data.mapper

import com.google.common.truth.Truth.assertThat
import com.raveline.gitclonemindera.data.local.entity.RepoEntity
import com.raveline.gitclonemindera.data.remote.dto.OwnerDto
import com.raveline.gitclonemindera.data.remote.dto.RepoDto
import org.junit.Test
import java.time.Instant

class RepoMappersTest {

    @Test
    fun `RepoDto toEntity should map all fields correctly`() {
        // Given
        val dto = createRepoDto(
            updatedAt = Instant.parse("2023-10-27T10:00:00Z")
        )

        // When
        val entity = dto.toEntity()

        // Then
        assertThat(entity.id).isEqualTo(dto.id)
        assertThat(entity.name).isEqualTo(dto.name)
        assertThat(entity.fullName).isEqualTo(dto.fullName)
        assertThat(entity.description).isEqualTo(dto.description)
        assertThat(entity.ownerLogin).isEqualTo(dto.owner.login)
        assertThat(entity.ownerAvatarUrl).isEqualTo(dto.owner.avatarUrl)
        assertThat(entity.language).isEqualTo(dto.language)
        assertThat(entity.stars).isEqualTo(dto.stargazersCount)
        assertThat(entity.forks).isEqualTo(dto.forksCount)
        assertThat(entity.watchers).isEqualTo(dto.watchersCount)
        assertThat(entity.openIssues).isEqualTo(dto.openIssuesCount)
        assertThat(entity.updatedAtEpochMillis).isEqualTo(dto.updatedAt?.toEpochMilli())
        assertThat(entity.htmlUrl).isEqualTo(dto.htmlUrl)
    }

    @Test
    fun `RepoDto toEntity should handle null fields`() {
        // Given
        val dto = createRepoDto(
            description = null,
            language = null,
            updatedAt = null
        )

        // When
        val entity = dto.toEntity()

        // Then
        assertThat(entity.description).isNull()
        assertThat(entity.language).isNull()
        assertThat(entity.updatedAtEpochMillis).isNull()
    }

    @Test
    fun `RepoEntity toDomain should map all fields correctly`() {
        // Given
        val entity = createRepoEntity(
            updatedAtEpochMillis = 1698393600000L // 2023-10-27T08:00:00Z
        )

        // When
        val domain = entity.toDomain()

        // Then
        assertThat(domain.id).isEqualTo(entity.id)
        assertThat(domain.name).isEqualTo(entity.name)
        assertThat(domain.fullName).isEqualTo(entity.fullName)
        assertThat(domain.description).isEqualTo(entity.description)
        assertThat(domain.ownerLogin).isEqualTo(entity.ownerLogin)
        assertThat(domain.ownerAvatarUrl).isEqualTo(entity.ownerAvatarUrl)
        assertThat(domain.language).isEqualTo(entity.language)
        assertThat(domain.stars).isEqualTo(entity.stars)
        assertThat(domain.forks).isEqualTo(entity.forks)
        assertThat(domain.watchers).isEqualTo(entity.watchers)
        assertThat(domain.openIssues).isEqualTo(entity.openIssues)
        assertThat(domain.updatedAt).isEqualTo(Instant.ofEpochMilli(entity.updatedAtEpochMillis!!))
        assertThat(domain.htmlUrl).isEqualTo(entity.htmlUrl)
    }

    @Test
    fun `RepoEntity toDomain should handle null fields`() {
        // Given
        val entity = createRepoEntity(
            description = null,
            language = null,
            updatedAtEpochMillis = null
        )

        // When
        val domain = entity.toDomain()

        // Then
        assertThat(domain.description).isNull()
        assertThat(domain.language).isNull()
        assertThat(domain.updatedAt).isNull()
    }

    private fun createRepoDto(
        id: Long = 123L,
        name: String = "android-app",
        fullName: String = "mindera/android-app",
        description: String? = "A sample app",
        owner: OwnerDto = OwnerDto(login = "mindera", avatarUrl = "https://avatar.url"),
        language: String? = "Kotlin",
        stargazersCount: Int = 100,
        forksCount: Int = 50,
        watchersCount: Int = 80,
        openIssuesCount: Int = 5,
        updatedAt: Instant? = Instant.now(),
        htmlUrl: String = "https://github.com/mindera/android-app"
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

    private fun createRepoEntity(
        id: Long = 123L,
        name: String = "android-app",
        fullName: String = "mindera/android-app",
        description: String? = "A sample app",
        ownerLogin: String = "mindera",
        ownerAvatarUrl: String = "https://avatar.url",
        language: String? = "Kotlin",
        stars: Int = 100,
        forks: Int = 50,
        watchers: Int = 80,
        openIssues: Int = 5,
        updatedAtEpochMillis: Long? = 1698393600000L,
        htmlUrl: String = "https://github.com/mindera/android-app"
    ) = RepoEntity(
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
        updatedAtEpochMillis = updatedAtEpochMillis,
        htmlUrl = htmlUrl
    )
    // endregion
}
