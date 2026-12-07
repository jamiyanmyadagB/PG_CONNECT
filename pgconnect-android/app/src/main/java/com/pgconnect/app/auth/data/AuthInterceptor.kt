package com.pgconnect.app.auth.data

import dagger.Lazy
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor
    @Inject
    constructor(
        private val tokenStorage: TokenStorage,
        private val authRepository: Lazy<AuthRepository>,
    ) : Interceptor {
        private val lock = Any()

        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val token = tokenStorage.getAccessToken()
            val authenticatedRequest = if (token != null) {
                request
                    .newBuilder()
                    .header(
                        "Authorization",
                        "Bearer $token",
                    ).build()
            } else {
                request
            }

            val response = chain.proceed(authenticatedRequest)

            if (response.code == 401) {
                synchronized(lock) {
                    val currentToken = tokenStorage.getAccessToken()
                    if (currentToken != null && currentToken != token) {
                        response.close()
                        val newRequest = request
                            .newBuilder()
                            .header(
                                "Authorization",
                                "Bearer $currentToken",
                            ).build()
                        return chain.proceed(newRequest)
                    }

                    val refreshResult = runBlocking { authRepository.get().refresh() }
                    if (refreshResult.isSuccess) {
                        val newToken = tokenStorage.getAccessToken()
                        if (newToken != null) {
                            response.close()
                            val retryRequest = request
                                .newBuilder()
                                .header(
                                    "Authorization",
                                    "Bearer $newToken",
                                ).build()
                            return chain.proceed(retryRequest)
                        }
                    }
                }
            }

            return response
        }
    }
