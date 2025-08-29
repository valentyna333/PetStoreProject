package com.petstore.api.enums

enum class PetStatus(val value: String) {
    AVAILABLE("available"),
    PENDING("pending"),
    SOLD("sold"),
    IN_INVENTORY("in inventory");

    override fun toString(): String = value
}
