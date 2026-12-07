package com.pgconnect.app.caretaker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.caretaker.api.CaretakerApi
import com.pgconnect.app.caretaker.domain.CaretakerDashboardMetrics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CaretakerDashboardViewModel @Inject constructor(
    private val caretakerApi: CaretakerApi,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CaretakerDashboardUiState())
    val uiState: StateFlow<CaretakerDashboardUiState> = _uiState.asStateFlow()

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val dashboard = caretakerApi.getDashboard()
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

data class CaretakerDashboardUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val dashboard: CaretakerDashboardMetrics? = null,
)