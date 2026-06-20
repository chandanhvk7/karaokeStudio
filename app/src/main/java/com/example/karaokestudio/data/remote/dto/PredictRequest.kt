package com.example.karaokestudio.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PredictRequest(
    val data: List<PredictRequestData>
)

data class PredictRequestData(
    val path: String,
    val meta: MetaData = MetaData()
)

data class MetaData(
    @SerializedName("_type")
    val type: String = "gradio.FileData"
)