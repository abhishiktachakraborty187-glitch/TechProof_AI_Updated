package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Clean abstraction for CV draft storage.
 * Keeps UI completely decoupled so a remote backend/API can be plugged in separately.
 */
interface CvRepository {
    suspend fun loadDraft(): CvData
    suspend fun saveDraft(cvData: CvData)
    suspend fun clearDraft()
}

class LocalCvDraftRepository(
    context: Context,
) : CvRepository {
    private val draftFile = File(context.applicationContext.filesDir, "techproof_cv_draft.json")
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val adapter = moshi.adapter(CvData::class.java)

    override suspend fun loadDraft(): CvData = withContext(Dispatchers.IO) {
        runCatching {
            if (draftFile.exists()) {
                adapter.fromJson(draftFile.readText()) ?: CvData()
            } else {
                CvData()
            }
        }.getOrDefault(CvData())
    }

    override suspend fun saveDraft(cvData: CvData) = withContext(Dispatchers.IO) {
        runCatching {
            draftFile.writeText(adapter.toJson(cvData))
        }
        Unit
    }

    override suspend fun clearDraft() = withContext(Dispatchers.IO) {
        runCatching {
            if (draftFile.exists()) draftFile.delete()
        }
        Unit
    }
}
