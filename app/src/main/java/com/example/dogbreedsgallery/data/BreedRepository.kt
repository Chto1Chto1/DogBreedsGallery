package com.example.dogbreedsgallery.data

import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.data.local.LocalDataSource
import com.example.dogbreedsgallery.data.remote.RemoteDataSource
import com.example.dogbreedsgallery.data.remote.toEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class BreedRepository(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource
) {

    val breeds: Flow<List<BreedEntity>> = localDataSource.getAllBreeds()

    val favoriteBreeds: Flow<List<BreedEntity>> = localDataSource.getFavoriteBreeds()

    fun getBreed(id: Int): Flow<BreedEntity?> = localDataSource.getBreedById(id)

    suspend fun refreshBreeds(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val remoteBreeds = remoteDataSource.getBreeds()
            val favoriteIds = localDataSource.getFavoriteIds().toSet()
            val entities = remoteBreeds.mapNotNull { dto ->
                dto.toEntity(isFavorite = dto.id.toIntOrNull() in favoriteIds)
            }
            localDataSource.saveBreeds(entities)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBreedImages(breedId: Int): Result<List<String>> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(remoteDataSource.getBreedImages(breedId).map { it.url })
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun setFavorite(id: Int, isFavorite: Boolean) {
        localDataSource.setFavorite(id, isFavorite)
    }

    suspend fun hasCachedBreeds(): Boolean = localDataSource.getBreedsCount() > 0
}