package com.raveline.gitclonemindera.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.raveline.gitclonemindera.domain.repository.GithubRepository
import com.raveline.gitclonemindera.ui.navigation.Destination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: GithubRepository,
) : ViewModel() {

    private val args: Destination.Details = try {
        savedStateHandle.toRoute()
    } catch (_: Exception) {
        val repoId = savedStateHandle.get<Long>("repoId")
            ?: throw IllegalArgumentException("repoId missing in SavedStateHandle")
        Destination.Details(repoId)
    }

    val uiState: StateFlow<DetailsUiState> = repository.observeRepository(args.repoId)
        .map { repo ->
            when (repo) {
                null -> DetailsUiState.Empty
                else -> DetailsUiState.Success(repo)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DetailsUiState.Loading,
        )
}
