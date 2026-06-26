package com.raveline.gitclonemindera.ui.util

import androidx.annotation.StringRes
import com.raveline.gitclonemindera.R
import com.raveline.gitclonemindera.core.result.AppError

@StringRes
fun AppError.toMessageRes(): Int = when (this) {
    AppError.Network -> R.string.error_network
    AppError.RateLimited -> R.string.error_rate_limited
    AppError.Server -> R.string.error_server
    AppError.Unknown -> R.string.error_unknown
}
