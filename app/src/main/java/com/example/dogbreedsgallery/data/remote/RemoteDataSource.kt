package com.example.dogbreedsgallery.data.remote

class RemoteDataSource(private val dogApi: DogApi) {

    suspend fun getBreeds(): List<BreedDto> = dogApi.getBreeds()

    suspend fun getBreedImages(breedId: Int): List<BreedImageDto> =
        dogApi.getBreedImages(breedId)
}