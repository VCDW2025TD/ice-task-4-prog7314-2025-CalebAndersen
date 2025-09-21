package com.example.memestreamapp.data.remote.model

data class MemeDto(
    val userId: String,
    val imageUrl: String,
    val caption: String,
    val lat: Double,
    val lng: Double,
    val timestamp: Long
)