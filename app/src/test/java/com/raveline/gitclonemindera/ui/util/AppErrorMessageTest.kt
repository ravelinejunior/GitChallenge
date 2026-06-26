package com.raveline.gitclonemindera.ui.util

import com.google.common.truth.Truth.assertThat
import com.raveline.gitclonemindera.R
import com.raveline.gitclonemindera.core.result.AppError
import org.junit.Test

class AppErrorMessageTest {

    @Test
    fun `each error maps to its own user-facing message`() {
        assertThat(AppError.Network.toMessageRes()).isEqualTo(R.string.error_network)
        assertThat(AppError.RateLimited.toMessageRes()).isEqualTo(R.string.error_rate_limited)
        assertThat(AppError.Server.toMessageRes()).isEqualTo(R.string.error_server)
        assertThat(AppError.Unknown.toMessageRes()).isEqualTo(R.string.error_unknown)
    }

    @Test
    fun `every error is mapped to a distinct resource`() {
        val messages = AppError.entries.map { it.toMessageRes() }

        assertThat(messages.toSet()).hasSize(AppError.entries.size)
    }
}
