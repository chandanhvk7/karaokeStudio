package com.example.karaokestudio.di

import com.example.karaokestudio.data.remote.HuggingFaceApi
import com.example.karaokestudio.data.repository.AudioRepositoryImpl
import com.example.karaokestudio.domain.repository.AudioRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // The base URL of the public Hugging Face Space we tested
    private const val BASE_URL = "https://high77-bgm-separator.hf.space/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            // The free AI takes 2-3 minutes, so standard 10s timeouts will crash the app.
            // We give it a generous 5-minute timeout.
            .connectTimeout(5, TimeUnit.MINUTES)
            .readTimeout(5, TimeUnit.MINUTES)
            .writeTimeout(5, TimeUnit.MINUTES)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideHuggingFaceApi(retrofit: Retrofit): HuggingFaceApi {
        return retrofit.create(HuggingFaceApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAudioRepository(api: HuggingFaceApi): AudioRepository {
        return AudioRepositoryImpl(api)
    }
}