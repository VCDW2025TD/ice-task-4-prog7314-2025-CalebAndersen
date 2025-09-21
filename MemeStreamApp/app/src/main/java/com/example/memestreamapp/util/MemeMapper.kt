package com.example.memestreamapp.util

import com.example.memestreamapp.data.local.entity.MemeEntity
import com.example.memestreamapp.data.remote.model.MemeDto

fun MemeDto.toMemeEntity(): MemeEntity {
    return MemeEntity(
        userId = userId,
        imageUrl = imageUrl,
        caption = caption,
        lat = lat,
        lng = lng,
        timestamp = timestamp
    )
}

fun MemeEntity.toMemeDto(): MemeDto {
    return MemeDto(
        userId = userId,
        imageUrl = imageUrl,
        caption = caption,
        lat = lat,
        lng = lng,
        timestamp = timestamp
    )
}