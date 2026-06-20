package com.example.karaokestudio.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UploadResponse(
    // Gradio usually returns an array of strings representing the temp file paths
    val paths: List<String>
)

// The response from the /call/predict call
data class PredictResponse(
    val data: List<PredictData>?
)

data class PredictData(
    val path: String?,
    val url: String?,
    @SerializedName("orig_name")
    val origName: String?
)