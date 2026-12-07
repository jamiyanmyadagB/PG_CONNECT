package com.pgconnect.app.owner.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.owner.api.OwnerApi
import com.pgconnect.app.owner.domain.OwnerDashboardMetrics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OwnerDashboardViewModel @Inject constructor(
    private val ownerApi: OwnerApi,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerDashboardUiState())
    val uiState: StateFlow<OwnerDashboardUiState> = _uiState.asStateFlow()

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val dashboard = ownerApi.getDashboard()
                _uiState.value = _uiState.value.copy(isLoading = false, dashboard = dashboard)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun refresh() {
        loadDashboard()
    }
}

data class OwnerDashboardUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val dashboard: OwnerDashboardMetrics? = null,
)