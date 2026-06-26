package com.raveline.gitclonemindera.domain.repository

import com.raveline.gitclonemindera.core.result.AppResult
import com.raveline.gitclonemindera.domain.model.Repository
import kotlinx.coroutines.flow.Flow

interface GithubRepository {

    fun observeRepositories(): Flow<List<Repository>>

    fun observeRepository(id: Long): Flow<Repository?>

    suspend fun refresh(language: String?): AppResult<Unit>
}
