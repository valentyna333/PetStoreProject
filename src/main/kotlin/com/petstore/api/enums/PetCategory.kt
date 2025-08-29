package com.petstore.api.enums

enum class PetCategory(val value: String) {
    ANIMAL("Animal"),
    DOG("Dog"),
    CAT("Cat"),
    BIRD("Bird"),
    FISH("Fish"),
    REPTILE("Reptile"),
    OTHER("Other");

    override fun toString(): String = value
}