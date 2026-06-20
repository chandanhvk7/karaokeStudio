package com.example.karaokestudio.domain.repository

import android.content.Context
import android.net.Uri
import com.example.karaokestudio.domain.model.StemSeparationResult
import com.example.karaokestudio.util.Resource

interface AudioRepository {
    // We pass the context here so the implementation can use FileHelper
    suspend fun processAudio(context: Context, uri: Uri): Resource<StemSeparationResult>
}