package com.raveline.gitclonemindera.ui.repositories

import com.raveline.gitclonemindera.core.result.AppError
import com.raveline.gitclonemindera.domain.model.Repository

data class RepositoriesUiState(
    val query: String = "",
    val repositories: List<Repository> = emptyList(),
    val isInitialLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: AppError? = null,
    val spinRepoId: Long? = null,
) {
    val hasContent: Boolean get() = repositories.isNotEmpty()

    val showFullScreenLoading: Boolean get() = isInitialLoading && !hasContent

    val isSearching: Boolean get() = isInitialLoading && hasContent

    val showFullScreenError: Boolean get() = error != null && !hasContent && !isInitialLoading

    val showEmpty: Boolean
        get() = !hasContent && !isInitialLoading && !isRefreshing && error == null

    val showInlineError: Boolean get() = error != null && hasContent
}
