package com.raveline.gitclonemindera.ui.repositories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raveline.gitclonemindera.core.result.AppError
import com.raveline.gitclonemindera.core.result.AppResult
import com.raveline.gitclonemindera.domain.repository.GithubRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@HiltViewModel
class RepositoriesViewModel @Inject constructor(
    private val repository: GithubRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")

    private val transientState = MutableStateFlow(TransientState())

    private val pendingSpinRepoId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<RepositoriesUiState> = combine(
        query,
        repository.observeRepositories(),
        transientState,
        pendingSpinRepoId,
    ) { query, repositories, transient, spinRepoId ->
        RepositoriesUiState(
            query = query,
            repositories = repositories,
            isInitialLoading = transient.isInitialLoading,
            isRefreshing = transient.isRefreshing,
            error = transient.error,
            spinRepoId = spinRepoId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = RepositoriesUiState(isInitialLoading = true),
    )

    init {
        query
            .debounce(SEARCH_DEBOUNCE_MILLIS.milliseconds)
            .distinctUntilChanged()
            .onEach { language -> load(language, isUserRefresh = false) }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun onClearQuery() {
        query.value = ""
    }

    fun onRefresh() {
        viewModelScope.launch { load(query.value, isUserRefresh = true) }
    }

    fun onRepositoryOpened(repoId: Long) {
        pendingSpinRepoId.value = repoId
    }

    fun onSpinConsumed(repoId: Long) {
        if (pendingSpinRepoId.value == repoId) pendingSpinRepoId.value = null
    }

    private suspend fun load(language: String, isUserRefresh: Boolean) {
        transientState.update {
            it.copy(
                isInitialLoading = !isUserRefresh,
                isRefreshing = isUserRefresh,
                error = null,
            )
        }
        val result = repository.refresh(language.takeIf { it.isNotBlank() })
        val error = (result as? AppResult.Failure)?.error

        // During type-driven search we keep transient errors silent so a working list
        // doesn't flash an error on every failed keystroke — but the rate limit is the
        // one the user must see (it explains why the list stopped updating).
        val suppressError = error != null &&
            error != AppError.RateLimited &&
            !isUserRefresh &&
            uiState.value.hasContent

        transientState.update {
            it.copy(
                isInitialLoading = false,
                isRefreshing = false,
                error = if (suppressError) null else error,
            )
        }
    }

    private data class TransientState(
        val isInitialLoading: Boolean = true,
        val isRefreshing: Boolean = false,
        val error: AppError? = null,
    )

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 350L
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
