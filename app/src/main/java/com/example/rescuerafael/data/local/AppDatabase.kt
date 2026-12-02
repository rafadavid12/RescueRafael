package com.example.rescuerafael.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.rescuerafael.data.local.dao.PetDao
import com.example.rescuerafael.data.local.entity.PetEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [PetEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pet_rescue_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    populateInitialData(database.petDao())
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun populateInitialData(petDao: PetDao) {
            val initialPets = listOf(
                PetEntity(
                    id = 1,
                    name = "Firulais",
                    breed = "Mestizo",
                    description = "Perrito muy juguetón y amigable, busca hogar amoroso.",
                    photoUri = "https://images.unsplash.com/photo-1543466835-00a7907e9de1",
                    latitude = 19.3559894,
                    longitude = -99.5977091,
                    isFavorite = false,
                    isReported = false
                ),
                PetEntity(
                    id = 2,
                    name = "Michi",
                    breed = "Gato Doméstico",
                    description = "Gatito tranquilo, le gusta dormir al sol.",
                    photoUri = "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba",
                    latitude = 19.3560000,
                    longitude = -99.5980000,
                    isFavorite = true,
                    isReported = false
                )
            )
            initialPets.forEach { petDao.insertPet(it) }
        }
    }
}