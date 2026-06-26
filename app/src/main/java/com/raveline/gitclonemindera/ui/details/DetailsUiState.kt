package com.raveline.gitclonemindera.ui.details

import com.raveline.gitclonemindera.domain.model.Repository

sealed interface DetailsUiState {

    data object Loading : DetailsUiState

    data class Success(val repository: Repository) : DetailsUiState

    data object Empty : DetailsUiState

    data class Error(val message: String) : DetailsUiState
}
