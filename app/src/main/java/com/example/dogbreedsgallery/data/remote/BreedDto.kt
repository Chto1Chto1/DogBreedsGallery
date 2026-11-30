package com.example.dogbreedsgallery.data.remote

import com.example.dogbreedsgallery.data.local.BreedEntity
import com.squareup.moshi.Json

data class BreedDto(
    val id: String,
    val name: String,
    val temperament: String?,
    val origin: String?,
    @Json(name = "life_span") val lifeSpan: String?,
    val description: String?,
    val history: String?,
    @Json(name = "reference_image_id") val referenceImageId: String?,
    val image: ImageDto?
)

data class ImageDto(
    val url: String?
)

data class BreedImageDto(
    val id: String,
    val url: String
)

fun BreedDto.toEntity(isFavorite: Boolean): BreedEntity? {
    val breedId = id.toIntOrNull() ?: return null
    return BreedEntity(
        id = breedId,
        name = name,
        temperament = temperament ?: "",
        origin = origin?.takeIf { it.isNotBlank() },
        lifeSpan = lifeSpan ?: "",
        description = description ?: history,
        imageUrl = image?.url
            ?: referenceImageId?.let { "https://cdn2.thedogapi.com/images/$it.jpg" }
            ?: "",
        isFavorite = isFavorite
    )
}