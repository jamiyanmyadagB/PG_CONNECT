package com.pgconnect.app.auth.data

import com.pgconnect.app.auth.api.AuthApi
import com.pgconnect.app.auth.domain.AuthResponse
import com.pgconnect.app.auth.domain.CreatePgRequest
import com.pgconnect.app.auth.domain.LoginRequest
import com.pgconnect.app.auth.domain.LoginWithCodeRequest
import com.pgconnect.app.auth.domain.PgResponse
import com.pgconnect.app.auth.domain.RefreshRequest
import com.pgconnect.app.auth.domain.RegisterRequest
import com.pgconnect.app.auth.domain.UserMe
import com.pgconnect.app.auth.domain.VerifyOtpRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository
    @Inject
    constructor(
        private val authApi: AuthApi,
        private val tokenStorage: TokenStorage,
    ) {
        suspend fun register(
            mode: String,
            email: String,
            pgJoinCode: String? = null,
            inviteCode: String? = null,
        ): Result<AuthResponse> {
            return try {
                val response = authApi.register(
                    RegisterRequest(
                        mode,
                        email,
                        pgJoinCode,
                        inviteCode,
                    ),
                )
                if (response.accessToken.isNotEmpty()) {
                    saveTokens(response)
                }
                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun login(email: String): Result<AuthResponse> {
            return try {
                val response = authApi.login(
                    LoginRequest(email),
                )
                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun loginWithCode(code: String, role: String): Result<AuthResponse> {
            return try {
                val response = authApi.loginWithCode(
                    LoginWithCodeRequest(code, role),
                )
                if (response.accessToken.isNotEmpty()) {
                    saveTokens(response)
                }
                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun verifyOtp(
            email: String,
            otp: String,
        ): Result<AuthResponse> {
            return try {
                val response = authApi.verifyOtp(
                    VerifyOtpRequest(email, otp),
                )
                if (response.accessToken.isNotEmpty()) {
                    saveTokens(response)
                }
                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun refresh(): Result<AuthResponse> {
            val refreshToken = tokenStorage.getRefreshToken()
                ?: return Result.failure(Exception("No refresh token"))
            return try {
                val response = authApi.refresh(
                    RefreshRequest(refreshToken),
                )
                if (response.accessToken.isNotEmpty()) {
                    saveTokens(response)
                }
                Result.success(response)
            } catch (e: Exception) {
                tokenStorage.clearAll()
                Result.failure(e)
            }
        }

        suspend fun logout(): Result<Unit> {
            return try {
                val refreshToken = tokenStorage.getRefreshToken()
                if (refreshToken != null) {
                    authApi.logout(
                        RefreshRequest(refreshToken),
                    )
                }
                tokenStorage.clearAll()
                Result.success(Unit)
            } catch (e: Exception) {
                tokenStorage.clearAll()
                Result.failure(e)
            }
        }

        suspend fun getMe(): Result<UserMe> {
            return try {
                val user = authApi.me()
                tokenStorage.saveUserId(user.id)
                tokenStorage.saveUserRole(user.role)
                Result.success(user)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun createPg(name: String): Result<PgResponse> {
            return try {
                val pg = authApi.createPg(
                    CreatePgRequest(name),
                )
                Result.success(pg)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        private fun saveTokens(response: AuthResponse) {
            tokenStorage.saveAccessToken(response.accessToken)
            tokenStorage.saveRefreshToken(response.refreshToken)
        }

        fun hasSession(): Boolean = tokenStorage.hasTokens()

        fun clearSession() = tokenStorage.clearAll()
    }
