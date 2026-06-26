package com.raveline.gitclonemindera.data.remote

import com.raveline.gitclonemindera.data.remote.dto.SearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GithubApi {

    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("sort") sort: String = "stars",
        @Query("order") order: String = "desc",
        @Query("per_page") perPage: Int = DEFAULT_PER_PAGE,
        @Query("page") page: Int = 1,
    ): SearchResponseDto

    companion object {
        const val BASE_URL = "https://api.github.com/"
        const val DEFAULT_PER_PAGE = 30
    }
}
