package com.example.rescuerafael.data.mapper

import com.example.rescuerafael.data.local.entity.PetEntity
import com.example.rescuerafael.domain.model.Pet

fun PetEntity.toDomain(): Pet {
    return Pet(
        id = id,
        name = name,
        breed = breed,
        description = description,
        photoUri = photoUri,
        latitude = latitude,
        longitude = longitude,
        isFavorite = isFavorite,
        isReported = isReported
    )
}

fun Pet.toEntity(): PetEntity {
    return PetEntity(
        id = id,
        name = name,
        breed = breed,
        description = description,
        photoUri = photoUri,
        latitude = latitude,
        longitude = longitude,
        isFavorite = isFavorite,
        isReported = isReported
    )
}