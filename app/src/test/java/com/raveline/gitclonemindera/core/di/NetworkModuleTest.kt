package com.raveline.gitclonemindera.core.di

import com.google.common.truth.Truth.assertThat
import com.raveline.gitclonemindera.data.remote.GithubApi
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Test
import retrofit2.Retrofit

class NetworkModuleTest {

    @Test
    fun `provideJson should configure ignoreUnknownKeys to true`() {
        // When
        val json = NetworkModule.provideJson()

        // Then
        assertThat(json.configuration.ignoreUnknownKeys).isTrue()
    }

    @Test
    fun `provideOkHttpClient should have expected interceptors`() {
        // When
        val okHttpClient = NetworkModule.provideOkHttpClient()

        // Then
        assertThat(okHttpClient).isNotNull()
        assertThat(okHttpClient.interceptors.size).isAtLeast(2)

        val hasLoggingInterceptor = okHttpClient.interceptors.any { it is HttpLoggingInterceptor }
        assertThat(hasLoggingInterceptor).isTrue()
    }

    @Test
    fun `provideRetrofit should use correct base url and client`() {
        // Given
        val client = OkHttpClient.Builder().build()
        val json = Json { ignoreUnknownKeys = true }

        // When
        val retrofit = NetworkModule.provideRetrofit(client, json)

        // Then
        assertThat(retrofit.baseUrl().toString()).isEqualTo(GithubApi.BASE_URL)
        assertThat(retrofit.callFactory()).isEqualTo(client)
    }

    @Test
    fun `provideGithubApi should create GithubApi implementation`() {
        // Given
        val retrofit = Retrofit.Builder()
            .baseUrl(GithubApi.BASE_URL)
            .build()

        // When
        val api = NetworkModule.provideGithubApi(retrofit)

        // Then
        assertThat(api).isNotNull()
        assertThat(api).isInstanceOf(GithubApi::class.java)
    }

    @Test
    fun `header interceptor should add User-Agent and Accept headers`() {
        // Given
        val okHttpClient = NetworkModule.provideOkHttpClient()
        val headerInterceptor = okHttpClient.interceptors.find { it !is HttpLoggingInterceptor }
        assertThat(headerInterceptor).isNotNull()

        val chain = mockk<Interceptor.Chain>()
        val originalRequest = Request.Builder().url("https://api.github.com").build()
        val requestSlot = slot<Request>()

        every { chain.request() } returns originalRequest
        every { chain.proceed(capture(requestSlot)) } returns mockk<Response>()

        // When
        headerInterceptor!!.intercept(chain)

        // Then
        val modifiedRequest = requestSlot.captured
        assertThat(modifiedRequest.header("User-Agent")).isEqualTo("GithubExplorer-Android")
        assertThat(modifiedRequest.header("Accept")).isEqualTo("application/vnd.github+json")
    }
}
