package com.example.rescuerafael.data.remote.dto

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

class FirebaseDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val petsCollection = firestore.collection("pets")

    fun getPetsStream(): Flow<List<PetFirebaseDto>> = callbackFlow {
        val listener = petsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val pets = snapshot?.documents?.mapNotNull { documentSnapshot ->
                val dto = documentSnapshot.toObject(PetFirebaseDto::class.java)
                dto?.apply { this.id = documentSnapshot.id }
            } ?: emptyList()
            trySend(pets)
        }
        awaitClose { listener.remove() }
    }

    // Convierte y comprime la imagen local a Base64 para almacenarla en Firestore
    suspend fun uploadImageIfNeeded(photoUri: String): String = withContext(Dispatchers.IO) {
        try {
            val isRemoteOrBase64 = photoUri.startsWith("http://") ||
                    photoUri.startsWith("https://") ||
                    photoUri.startsWith("data:image")

            if (photoUri.isNotBlank() && !isRemoteOrBase64) {
                val cleanPath = photoUri.removePrefix("file://")
                val file = File(cleanPath)

                if (file.exists()) {
                    // Decodificar el archivo original
                    val originalBitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return@withContext photoUri

                    // Redimensionar para optimizar peso (máx 600px en su lado mayor)
                    val maxDimension = 600
                    val width = originalBitmap.width
                    val height = originalBitmap.height
                    val ratio = width.toFloat() / height.toFloat()

                    val (targetWidth, targetHeight) = if (width > height) {
                        Pair(maxDimension, (maxDimension / ratio).toInt())
                    } else {
                        Pair((maxDimension * ratio).toInt(), maxDimension)
                    }

                    val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)

                    // Comprimir a JPEG con calidad al 70%
                    val outputStream = ByteArrayOutputStream()
                    resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
                    val byteArray = outputStream.toByteArray()

                    // Retornar data URI lista para ser renderizada en UI o guardada en Firestore
                    val base64String = Base64.encodeToString(byteArray, Base64.NO_WRAP)
                    "data:image/jpeg;base64,$base64String"
                } else {
                    photoUri
                }
            } else {
                photoUri
            }
        } catch (e: Exception) {
            e.printStackTrace()
            photoUri
        }
    }

    suspend fun savePet(dto: PetFirebaseDto): String {
        val docRef = if (dto.id.isBlank()) petsCollection.document() else petsCollection.document(dto.id)
        dto.id = docRef.id
        docRef.set(dto).await()
        return docRef.id
    }

    suspend fun updatePet(dto: PetFirebaseDto) {
        if (dto.id.isNotBlank()) {
            petsCollection.document(dto.id).set(dto).await()
        } else {
            val query = petsCollection.whereEqualTo("localId", dto.localId).get().await()
            for (doc in query.documents) {
                doc.reference.set(dto).await()
            }
        }
    }

    suspend fun deletePet(localId: Int) {
        val query = petsCollection.whereEqualTo("localId", localId).get().await()
        for (doc in query.documents) {
            doc.reference.delete().await()
        }
    }
}