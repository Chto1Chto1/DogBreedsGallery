package com.example.dogbreedsgallery.data.local

import kotlinx.coroutines.flow.Flow

class LocalDataSource(private val breedDao: BreedDao) {

    fun getAllBreeds(): Flow<List<BreedEntity>> = breedDao.getAllBreeds()

    fun getFavoriteBreeds(): Flow<List<BreedEntity>> = breedDao.getFavoriteBreeds()

    fun getBreedById(id: Int): Flow<BreedEntity?> = breedDao.getBreedById(id)

    suspend fun getFavoriteIds(): List<Int> = breedDao.getFavoriteIds()

    suspend fun saveBreeds(breeds: List<BreedEntity>) = breedDao.upsertBreeds(breeds)

    suspend fun setFavorite(id: Int, isFavorite: Boolean) =
        breedDao.setFavorite(id, isFavorite)

    suspend fun getBreedsCount(): Int = breedDao.getBreedsCount()
}