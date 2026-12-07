package com.pgconnect.app.di

import com.pgconnect.app.BuildConfig
import com.pgconnect.app.auth.api.AuthApi
import com.pgconnect.app.auth.data.AuthInterceptor
import com.pgconnect.app.caretaker.api.CaretakerApi
import com.pgconnect.app.owner.api.OwnerApi
import com.pgconnect.app.resident.api.NoticeApi
import com.pgconnect.app.resident.api.ResidentApi
import com.pgconnect.app.data.remote.HealthApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun json(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun okHttpClient(authInterceptor: AuthInterceptor): OkHttpClient =
        OkHttpClient
            .Builder()
            .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                },
            ).build()

    @Provides
    @Singleton
    fun originRetrofit(
        client: OkHttpClient,
        json: Json,
    ): Retrofit =
        Retrofit
            .Builder()
            .baseUrl(BuildConfig.API_BASE_URL + "/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun healthApi(retrofit: Retrofit): HealthApi = retrofit.create(HealthApi::class.java)

    @Provides
    @Singleton
    fun authApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun residentApi(retrofit: Retrofit): ResidentApi = retrofit.create(ResidentApi::class.java)

    @Provides
    @Singleton
    fun noticeApi(retrofit: Retrofit): NoticeApi = retrofit.create(NoticeApi::class.java)

    @Provides
    @Singleton
    fun caretakerApi(retrofit: Retrofit): CaretakerApi = retrofit.create(CaretakerApi::class.java)

    @Provides
    @Singleton
    fun ownerApi(retrofit: Retrofit): OwnerApi = retrofit.create(OwnerApi::class.java)
}
