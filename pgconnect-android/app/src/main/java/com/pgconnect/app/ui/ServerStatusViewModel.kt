package com.pgconnect.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.data.ServerStatusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ServerStatusUiState {
    data object Loading : ServerStatusUiState()

    data class Success(
        val status: String,
        val checkedAtEpochMs: Long,
    ) : ServerStatusUiState()

    data class Error(
        val message: String,
    ) : ServerStatusUiState()
}

@HiltViewModel
class ServerStatusViewModel
    @Inject
    constructor(
        private val repository: ServerStatusRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<ServerStatusUiState>(ServerStatusUiState.Loading)
        val uiState: StateFlow<ServerStatusUiState> = _uiState.asStateFlow()

        init {
            refresh()
        }

        fun refresh() {
            _uiState.value = ServerStatusUiState.Loading
            viewModelScope.launch {
                repository
                    .probe()
                    .onSuccess { _uiState.value = ServerStatusUiState.Success(it.status, System.currentTimeMillis()) }
                    .onFailure { _uiState.value = ServerStatusUiState.Error(it.message ?: "Unknown error") }
            }
        }
    }
