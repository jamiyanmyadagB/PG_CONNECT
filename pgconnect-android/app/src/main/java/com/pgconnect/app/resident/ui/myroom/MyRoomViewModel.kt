package com.pgconnect.app.resident.ui.myroom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.resident.data.ResidentRepository
import com.pgconnect.app.resident.domain.DashboardResponse
import com.pgconnect.app.resident.domain.RoomResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MyRoomUiState(
    val hasAllocation: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    val room: RoomResponse? = null,
)

@HiltViewModel
class MyRoomViewModel @Inject constructor(
    private val repository: ResidentRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyRoomUiState())
    val uiState: StateFlow<MyRoomUiState> = _uiState.asStateFlow()

    init {
        loadMyRoom()
    }

    fun loadMyRoom() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val room = repository.getMyRoom()
                _uiState.value = _uiState.value.copy(isLoading = false, room = room)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message ?: "Failed to load room info")
            }
        }
    }
}