package com.example.karaokestudio.data.repository

import android.content.Context
import android.net.Uri
import com.example.karaokestudio.data.remote.HuggingFaceApi
import com.example.karaokestudio.data.remote.dto.PredictRequest
import com.example.karaokestudio.data.remote.dto.PredictRequestData
import com.example.karaokestudio.domain.model.StemSeparationResult
import com.example.karaokestudio.domain.repository.AudioRepository
import com.example.karaokestudio.util.FileHelper
import com.example.karaokestudio.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import javax.inject.Inject

class AudioRepositoryImpl @Inject constructor(
    private val api: HuggingFaceApi
) : AudioRepository {

    override suspend fun processAudio(context: Context, uri: Uri): Resource<StemSeparationResult> {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Convert Android URI to a real File using our helper
                val audioFile = FileHelper.getFileFromUri(context, uri)
                    ?: return@withContext Resource.Error("Failed to read the audio file.")

                // 2. Prepare the File for Multipart Upload
                val requestFile = audioFile.asRequestBody("audio/*".toMediaTypeOrNull())
                val filePart = MultipartBody.Part.createFormData(
                    "files", // Gradio API expects the parameter name to be "files"
                    audioFile.name,
                    requestFile
                )

                // 3. Upload the file to Hugging Face temporary storage
                val uploadResponsePaths = api.uploadAudio(filePart)
                if (uploadResponsePaths.isEmpty()) {
                    return@withContext Resource.Error("Upload failed, no path returned.")
                }
                val uploadedPath = uploadResponsePaths[0]

                // 4. Tell the AI model to process the uploaded file
                val predictRequest = PredictRequest(
                    data = listOf(PredictRequestData(path = uploadedPath))
                )
                val predictResponse = api.separateAudio(predictRequest)

                // 5. Parse the results (Gradio returns an array of files)
                // Assuming Index 0 is Vocals and Index 1 is Instrumental
                val resultData = predictResponse.data
                if (resultData != null && resultData.size >= 2) {
                    val vocalsFile = resultData[0]
                    val instrumentalFile = resultData[1]

                    // We now have the URLs for the separated audio!
                    Resource.Success(
                        StemSeparationResult(
                            vocalsUrl = vocalsFile.url ?: "",
                            instrumentalUrl = instrumentalFile.url ?: "",
                            isSuccess = true
                        )
                    )
                } else {
                    Resource.Error("AI processing succeeded, but failed to parse output files.")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Resource.Error("Network error: ${e.localizedMessage}")
            }
        }
    }
}