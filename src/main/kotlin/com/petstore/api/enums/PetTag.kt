package com.petstore.api.enums

enum class PetTag(val value: String) {
    FRIENDLY("friendly"),
    AGGRESSIVE("aggressive"),
    CUTE("cute");

    override fun toString(): String = value
}
