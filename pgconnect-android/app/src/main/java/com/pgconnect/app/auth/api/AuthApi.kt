package com.pgconnect.app.auth.api

import com.pgconnect.app.auth.domain.AuthResponse
import com.pgconnect.app.auth.domain.CreatePgRequest
import com.pgconnect.app.auth.domain.LoginRequest
import com.pgconnect.app.auth.domain.LoginWithCodeRequest
import com.pgconnect.app.auth.domain.PgResponse
import com.pgconnect.app.auth.domain.RefreshRequest
import com.pgconnect.app.auth.domain.RegisterRequest
import com.pgconnect.app.auth.domain.UserMe
import com.pgconnect.app.auth.domain.VerifyOtpRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest,
    ): AuthResponse

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest,
    ): AuthResponse

    @POST("auth/login-with-code")
    suspend fun loginWithCode(
        @Body request: LoginWithCodeRequest,
    ): AuthResponse

    @POST("auth/verify-otp")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest,
    ): AuthResponse

    @POST("auth/refresh")
    suspend fun refresh(
        @Body request: RefreshRequest,
    ): AuthResponse

    @POST("auth/logout")
    suspend fun logout(
        @Body request: RefreshRequest,
    ): AuthResponse

    @GET("auth/me")
    suspend fun me(): UserMe

    @POST("pgs")
    suspend fun createPg(
        @Body request: CreatePgRequest,
    ): PgResponse
}
