package com.example.rescuerafael.domain.model

data class Pet(
    val id: Int = 0,
    val name: String,
    val breed: String,
    val description: String,
    val photoUri: String,
    val latitude: Double,
    val longitude: Double,
    val isFavorite: Boolean = false,
    val isReported: Boolean = false
)