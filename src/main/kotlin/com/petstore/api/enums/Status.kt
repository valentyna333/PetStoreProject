package com.petstore.api.enums

enum class OrderStatus(val value: String) {
    PLACED("placed"),
    APPROVED("approved"),
    DELIVERED("delivered");

    override fun toString(): String = value
}
