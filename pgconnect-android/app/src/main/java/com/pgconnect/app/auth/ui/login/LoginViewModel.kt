package com.pgconnect.app.auth.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.auth.data.AuthRepository
import com.pgconnect.app.auth.domain.AuthRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val selectedRole: AuthRole = AuthRole.RESIDENT,
    val code: String = "",
    val step: LoginStep = LoginStep.ROLE_SELECT,
    val isLoading: Boolean = false,
    val error: String? = null,
    val serverRole: String? = null,
    val showRoleMismatch: Boolean = false,
)

enum class LoginStep {
    ROLE_SELECT,
    CODE,
}

@HiltViewModel
class LoginViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(LoginUiState())
        val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

        fun selectRole(role: AuthRole) {
            _uiState.value = _uiState.value.copy(selectedRole = role)
        }

        fun updateCode(code: String) {
            _uiState.value = _uiState.value.copy(code = code)
        }

        fun proceedToCode() {
            _uiState.value = _uiState.value.copy(step = LoginStep.CODE, error = null)
        }

        fun login() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val result = authRepository.loginWithCode(
                    _uiState.value.code,
                    _uiState.value.selectedRole.name,
                )
                if (result.isSuccess) {
                    val userResult = authRepository.getMe()
                    if (userResult.isSuccess) {
                        val user = userResult.getOrNull()!!
                        val serverRole = user.role
                        val selectedRole = _uiState.value.selectedRole.name
                        if (serverRole != selectedRole) {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                serverRole = serverRole,
                                showRoleMismatch = true,
                            )
                        } else {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                serverRole = serverRole,
                            )
                        }
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exceptionOrNull()?.message ?: "Invalid code",
                    )
                }
            }
        }

        fun clearError() {
            _uiState.value = _uiState.value.copy(error = null)
        }

        fun dismissRoleMismatch() {
            _uiState.value = _uiState.value.copy(showRoleMismatch = false)
        }
    }