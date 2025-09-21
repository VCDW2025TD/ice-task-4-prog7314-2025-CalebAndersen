package com.example.memestreamapp.data.remote

import com.example.memestreamapp.data.remote.model.MemeDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface MemeApiService {
    @GET("memes")
    suspend fun getMemes(@Query("userId") userId: String? = null): List<MemeDto>

    @POST("memes")
    suspend fun postMeme(@Body meme: MemeDto): MemeDto
}