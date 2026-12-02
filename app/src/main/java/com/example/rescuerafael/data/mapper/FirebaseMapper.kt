package com.example.rescuerafael.data.mapper

import com.example.rescuerafael.data.remote.dto.PetFirebaseDto
import com.example.rescuerafael.domain.model.Pet

fun PetFirebaseDto.toDomain(): Pet {
    return Pet(
        id = this.localId,
        name = this.name,
        breed = this.breed,
        description = this.description,
        photoUri = this.photoUri,
        latitude = this.latitude,
        longitude = this.longitude,
        isFavorite = this.isFavorite,
        isReported = this.isReported
    )
}

fun Pet.toFirebaseDto(firestoreId: String = ""): PetFirebaseDto {
    return PetFirebaseDto(
        id = firestoreId,
        localId = this.id,
        name = this.name,
        breed = this.breed,
        description = this.description,
        photoUri = this.photoUri,
        latitude = this.latitude,
        longitude = this.longitude,
        isFavorite = this.isFavorite,
        isReported = this.isReported
    )
}