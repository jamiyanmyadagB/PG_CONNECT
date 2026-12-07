package com.pgconnect.app.resident.ui.payments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.resident.api.ResidentApi
import com.pgconnect.app.resident.domain.BillResponse
import com.pgconnect.app.resident.domain.PaymentHistoryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentsViewModel @Inject constructor(
    private val residentApi: ResidentApi,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentsUiState())
    val uiState: StateFlow<PaymentsUiState> = _uiState.asStateFlow()

    fun loadBills() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val bills = residentApi.getBills()
                _uiState.value = _uiState.value.copy(isLoading = false, bills = bills)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun loadPayments() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val payments = residentApi.getPayments()
                _uiState.value = _uiState.value.copy(isLoading = false, payments = payments)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }
}

data class PaymentsUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val bills: List<BillResponse> = emptyList(),
    val payments: List<PaymentHistoryResponse> = emptyList(),
)