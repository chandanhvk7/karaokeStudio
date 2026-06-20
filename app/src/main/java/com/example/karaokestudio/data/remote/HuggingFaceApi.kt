package com.example.karaokestudio.data.remote

import com.example.karaokestudio.data.remote.dto.PredictRequest
import com.example.karaokestudio.data.remote.dto.PredictResponse
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface HuggingFaceApi{

    @Multipart
    @POST("upload")
    suspend fun uploadAudio(
        @Part file: MultipartBody.Part
    ): List<String>

    @POST("call/predict")
    suspend fun separateAudio(
        @Body request: PredictRequest
    ): PredictResponse
}