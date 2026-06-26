package com.raveline.gitclonemindera.data.remote.serializer

import com.google.common.truth.Truth.assertThat
import com.raveline.gitclonemindera.data.remote.dto.OwnerDto
import com.raveline.gitclonemindera.data.remote.dto.RepoDto
import kotlinx.serialization.json.Json
import org.junit.Test
import java.time.Instant

class InstantIso8601SerializerTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `decodes valid ISO-8601 timestamp into Instant`() {
        // Given
        val timestamp = "\"2023-10-27T10:00:00Z\""

        // When
        val result = decode(timestamp)

        // Then
        assertThat(result.updatedAt).isEqualTo(Instant.parse("2023-10-27T10:00:00Z"))
    }

    @Test
    fun `decodes JSON null into null`() {
        // Given
        val timestamp = "null"

        // When
        val result = decode(timestamp)

        // Then
        assertThat(result.updatedAt).isNull()
    }

    @Test
    fun `decodes malformed timestamp into null instead of failing`() {
        // Given
        val timestamp = "\"not-a-date\""

        // When
        val result = decode(timestamp)

        // Then
        assertThat(result.updatedAt).isNull()
    }

    @Test
    fun `round-trips an Instant back to its ISO-8601 string`() {
        // Given
        val dto = createRepoDto(
            updatedAt = Instant.parse("2023-10-27T10:00:00Z")
        )

        // When
        val encoded = json.encodeToString(dto)
        val decoded: RepoDto = json.decodeFromString(encoded)

        // Then
        assertThat(decoded.updatedAt).isEqualTo(dto.updatedAt)
    }

    // region Helpers
    private fun decode(updatedAt: String): RepoDto = json.decodeFromString(
        """
        {
          "id": 1,
          "name": "repo",
          "full_name": "owner/repo",
          "owner": { "login": "owner", "avatar_url": "url" },
          "html_url": "url",
          "updated_at": $updatedAt
        }
        """.trimIndent()
    )

    private fun createRepoDto(
        id: Long = 1L,
        name: String = "repo",
        fullName: String = "owner/repo",
        owner: OwnerDto = OwnerDto("owner", "url"),
        updatedAt: Instant? = null,
        htmlUrl: String = "url"
    ) = RepoDto(
        id = id,
        name = name,
        fullName = fullName,
        owner = owner,
        updatedAt = updatedAt,
        htmlUrl = htmlUrl
    )
    // endregion
}
