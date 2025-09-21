package com.example.memestreamapp.data.repository

import android.content.Context
import com.example.memestreamapp.data.local.dao.MemeDao
import com.example.memestreamapp.data.remote.MemeApiService
import com.example.memestreamapp.data.remote.model.MemeDto
import com.example.memestreamapp.util.ConnectivityObserver
import com.example.memestreamapp.util.toMemeEntity
import com.example.memestreamapp.util.toMemeDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

class MemeRepository(
    private val memeDao: MemeDao,
    private val memeApiService: MemeApiService,
    private val connectivityObserver: ConnectivityObserver
) {

    fun getMemes(userId: String? = null): Flow<List<MemeDto>> = flow {
        // Emit cached data first
        memeDao.getAllMemes().first().let { cachedMemes ->
            emit(cachedMemes.map { it.toMemeDto() })
        }

        // Try to fetch from network if online
        if (connectivityObserver.observe().first() == ConnectivityObserver.Status.Available) {
            try {
                val networkMemes = memeApiService.getMemes(userId)
                memeDao.deleteAllMemes() // Clear old cache
                memeDao.insertAll(networkMemes.map { it.toMemeEntity() })
                emit(networkMemes) // Emit fresh network data
            } catch (e: Exception) {
                // Handle network error, continue with cached data
                e.printStackTrace()
            }
        }
    }

    suspend fun postMeme(meme: MemeDto): MemeDto {
        return if (connectivityObserver.observe().first() == ConnectivityObserver.Status.Available) {
            val postedMeme = memeApiService.postMeme(meme)
            memeDao.insertMeme(postedMeme.toMemeEntity())
            postedMeme
        } else {
            // For offline posting, we might save to a 'pending' table and sync later
            // For now, just throw an exception or return a placeholder
            throw Exception("No internet connection to post meme")
        }
    }
}