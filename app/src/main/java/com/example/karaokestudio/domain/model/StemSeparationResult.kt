package com.example.karaokestudio.domain.model

data class StemSeparationResult(
    val vocalsUrl: String,
    val instrumentalUrl: String,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)