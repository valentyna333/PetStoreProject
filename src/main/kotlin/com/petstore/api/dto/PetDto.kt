package com.petstore.api.dto

import com.github.javafaker.Faker
import com.google.gson.Gson
import com.petstore.api.enums.PetCategory
import com.petstore.api.enums.PetStatus
import com.petstore.api.enums.PetTag
import kotlin.random.Random

/**
 * Defines the data model for creating a pet in the Petstore API.
 *
 * This file includes:
 * - [PetBodyDto]: the main request body for creating a pet
 * - [CategoryDto]: the category to which the pet belongs
 * - [TagDto]: tags associated with the pet
 *
 * Random values and fake data are used to simulate realistic input for testing or demo purposes.
 */
data class PetBodyDto(
    val id: Int? = Random.nextInt(1, 1000),
    val categoryDto: CategoryDto? = CategoryDto(),
    val name: String? = Faker().animal().name(),
    val photoUrls: List<String>? = listOf(Faker().internet().url()),
    val tagDtos: List<TagDto>? = listOf(TagDto()),
    val status: String? = PetStatus.AVAILABLE.value
) {
    fun toJsonString(): String {
        return Gson().toJson(this)
    }
}

data class CategoryDto(
    val id: Int? = Random.nextInt(1, 5),
    val name: String? = PetCategory.ANIMAL.value
)

data class TagDto(
    val id: Int? = Random.nextInt(1, 20),
    val name: String? = PetTag.CUTE.value
)
