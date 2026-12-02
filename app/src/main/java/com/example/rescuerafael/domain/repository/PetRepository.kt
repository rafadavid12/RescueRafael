package com.example.rescuerafael.domain.repository

import com.example.rescuerafael.domain.model.Pet
import kotlinx.coroutines.flow.Flow

interface PetRepository {
    fun getAdoptionPets(): Flow<List<Pet>>
    fun getReportedPets(): Flow<List<Pet>>
    fun getFavoritePets(): Flow<List<Pet>>
    suspend fun insertPet(pet: Pet)
    suspend fun updatePet(pet: Pet)
    suspend fun deletePet(pet: Pet)
}