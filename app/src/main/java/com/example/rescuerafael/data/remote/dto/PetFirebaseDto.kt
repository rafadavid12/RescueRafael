package com.example.rescuerafael.data.remote.dto

data class PetFirebaseDto(
    var id: String = "",
    var localId: Int = 0,
    var name: String = "",
    var breed: String = "",
    var description: String = "",
    var photoUri: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var isFavorite: Boolean = false,
    var isReported: Boolean = false
)