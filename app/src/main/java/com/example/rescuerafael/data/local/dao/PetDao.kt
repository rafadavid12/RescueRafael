package com.example.rescuerafael.data.local.dao

import androidx.room.*
import com.example.rescuerafael.data.local.entity.PetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {
    @Query("SELECT * FROM pets WHERE isReported = 0")
    fun getAdoptionPets(): Flow<List<PetEntity>>

    @Query("SELECT * FROM pets WHERE isReported = 1")
    fun getReportedPets(): Flow<List<PetEntity>>

    @Query("SELECT * FROM pets WHERE isFavorite = 1")
    fun getFavoritePets(): Flow<List<PetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: PetEntity)

    @Update
    suspend fun updatePet(pet: PetEntity)

    @Delete
    suspend fun deletePet(pet: PetEntity)
}