package com.vald3nir.toolkit.core.baseclasses

sealed interface BaseUiState {
    data object IdleState : BaseUiState
    data object EmptyState : BaseUiState
    data class ShowState(val data: Any? = null) : BaseUiState
    data object LoadingState : BaseUiState
    data class ErrorState(val message: String) : BaseUiState
    data object OffLineState : BaseUiState
    data object FinishState : BaseUiState
}