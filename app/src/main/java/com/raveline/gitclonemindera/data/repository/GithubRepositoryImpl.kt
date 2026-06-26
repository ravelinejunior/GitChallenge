package com.raveline.gitclonemindera.data.repository

import com.raveline.gitclonemindera.core.di.IoDispatcher
import com.raveline.gitclonemindera.core.result.AppError
import com.raveline.gitclonemindera.core.result.AppResult
import com.raveline.gitclonemindera.data.local.RepoDao
import com.raveline.gitclonemindera.data.mapper.toDomain
import com.raveline.gitclonemindera.data.mapper.toEntity
import com.raveline.gitclonemindera.data.remote.GithubApi
import com.raveline.gitclonemindera.domain.model.Repository
import com.raveline.gitclonemindera.domain.repository.GithubRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GithubRepositoryImpl @Inject constructor(
    private val api: GithubApi,
    private val dao: RepoDao,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : GithubRepository {

    override fun observeRepositories(): Flow<List<Repository>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeRepository(id: Long): Flow<Repository?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun refresh(language: String?): AppResult<Unit> = withContext(ioDispatcher) {
        try {
            val response = api.searchRepositories(query = buildQuery(language))
            dao.replaceAll(response.items.map { it.toEntity() })
            AppResult.Success(Unit)
        } catch (e: HttpException) {
            AppResult.Failure(e.toAppError())
        } catch (e: IOException) {
            AppResult.Failure(AppError.Network)
        } catch (e: Exception) {
            AppResult.Failure(AppError.Unknown)
        }
    }

    private fun buildQuery(language: String?): String {
        val trimmed = language?.trim().orEmpty()
        return if (trimmed.isEmpty()) {
            DEFAULT_QUERY
        } else {
            "language:$trimmed"
        }
    }

    private fun HttpException.toAppError(): AppError = when (code()) {
        403, 429 -> AppError.RateLimited
        else -> AppError.Server
    }

    private companion object {
        const val DEFAULT_QUERY = "stars:>10000"
    }
}
