package com.pgconnect.app.resident.ui.complaints

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.resident.api.ResidentApi
import com.pgconnect.app.resident.data.ComplaintsRepository
import com.pgconnect.app.resident.domain.ComplaintResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ComplaintsViewModel @Inject constructor(
    private val repository: ComplaintsRepository,
    private val residentApi: ResidentApi,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComplaintsUiState())
    val uiState: StateFlow<ComplaintsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeComplaints().collect { list ->
                _uiState.value = _uiState.value.copy(complaints = list)
            }
        }
    }

    fun loadComplaints() = refresh()

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                repository.refresh()
                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun raiseComplaint(description: String, priority: String, mediaUrl: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                repository.raiseComplaint(description, priority, mediaUrl)
                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun categorize(description: String) {
        viewModelScope.launch {
            try {
                val result = residentApi.categorize(description)
                _uiState.value = _uiState.value.copy(
                    suggestedCategory = result.category,
                    suggestedPriority = result.priority,
                )
            } catch (e: Exception) {
                // Keep the form usable even if AI categorization fails
                _uiState.value = _uiState.value.copy(suggestedCategory = "", suggestedPriority = "")
            }
        }
    }

    fun clearSuggestedCategory() {
        _uiState.value = _uiState.value.copy(suggestedCategory = "", suggestedPriority = "")
    }
}

data class ComplaintsUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val complaints: List<ComplaintResponse> = emptyList(),
    val suggestedCategory: String = "",
    val suggestedPriority: String = "",
)