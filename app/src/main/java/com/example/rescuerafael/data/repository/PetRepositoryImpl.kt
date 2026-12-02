package com.example.rescuerafael.data.repository

import com.example.rescuerafael.data.local.dao.PetDao
import com.example.rescuerafael.data.mapper.toDomain
import com.example.rescuerafael.data.mapper.toEntity
import com.example.rescuerafael.data.mapper.toFirebaseDto
import com.example.rescuerafael.data.remote.dto.FirebaseDataSource
import com.example.rescuerafael.domain.model.Pet
import com.example.rescuerafael.domain.repository.PetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PetRepositoryImpl(
    private val petDao: PetDao,
    private val firebaseDataSource: FirebaseDataSource = FirebaseDataSource()
) : PetRepository {

    override fun getAdoptionPets(): Flow<List<Pet>> {
        return petDao.getAdoptionPets().map { list -> list.map { it.toDomain() } }
    }

    override fun getReportedPets(): Flow<List<Pet>> {
        return petDao.getReportedPets().map { list -> list.map { it.toDomain() } }
    }

    override fun getFavoritePets(): Flow<List<Pet>> {
        return petDao.getFavoritePets().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun insertPet(pet: Pet) {
        // 1. Guardar primero en Room local
        petDao.insertPet(pet.toEntity())

        // 2. Subir imagen a Storage y registrar en Firestore sin duplicar
        try {
            val remoteImageUrl = firebaseDataSource.uploadImageIfNeeded(pet.photoUri)
            val petWithRemoteImage = pet.copy(photoUri = remoteImageUrl)
            firebaseDataSource.savePet(petWithRemoteImage.toFirebaseDto())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun updatePet(pet: Pet) {
        petDao.updatePet(pet.toEntity())
        try {
            firebaseDataSource.updatePet(pet.toFirebaseDto())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun deletePet(pet: Pet) {
        petDao.deletePet(pet.toEntity())
        try {
            firebaseDataSource.deletePet(pet.id)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}