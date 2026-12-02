package com.example.rescuerafael.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pets")
data class PetEntity(
    @PrimaryKey(autoGenerate = true)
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