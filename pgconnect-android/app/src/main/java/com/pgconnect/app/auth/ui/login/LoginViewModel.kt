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
    val email: String = "",
    val otp: String = "",
    val step: LoginStep = LoginStep.ROLE_SELECT,
    val isLoading: Boolean = false,
    val error: String? = null,
    val serverRole: String? = null,
    val showRoleMismatch: Boolean = false,
    val otpAttemptsLeft: Int = 5,
    val resendTimerSeconds: Int = 0,
)

enum class LoginStep {
    ROLE_SELECT,
    EMAIL,
    OTP,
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

        fun updateEmail(email: String) {
            _uiState.value = _uiState.value.copy(email = email)
        }

        fun updateOtp(otp: String) {
            _uiState.value = _uiState.value.copy(otp = otp)
        }

        fun proceedToEmail() {
            _uiState.value = _uiState.value.copy(step = LoginStep.EMAIL, error = null)
        }

        fun requestOtp() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val result = authRepository.login(_uiState.value.email)
                if (result.isSuccess) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        step = LoginStep.OTP,
                        resendTimerSeconds = 60,
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exceptionOrNull()?.message ?: "Failed to send OTP",
                    )
                }
            }
        }

        fun verifyOtp() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val result = authRepository.verifyOtp(_uiState.value.email, _uiState.value.otp)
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
                        error = "Invalid OTP",
                        otpAttemptsLeft = (_uiState.value.otpAttemptsLeft - 1).coerceAtLeast(0),
                    )
                }
            }
        }

        fun register(
            mode: String,
            email: String,
            pgJoinCode: String? = null,
            inviteCode: String? = null,
        ) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val result = authRepository.register(mode, email, pgJoinCode, inviteCode)
                if (result.isSuccess) {
                    val response = result.getOrNull()!!
                    if (response.accessToken.isNotEmpty()) {
                        // Auto-logged in (shouldn't happen for registration, but handle)
                        _uiState.value = _uiState.value.copy(isLoading = false)
                    } else {
                        // OTP sent, go to OTP step
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            step = LoginStep.OTP,
                            resendTimerSeconds = 60,
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exceptionOrNull()?.message ?: "Registration failed",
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
