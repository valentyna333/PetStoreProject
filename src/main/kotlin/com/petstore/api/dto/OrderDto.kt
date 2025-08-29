package com.petstore.api.dto

import com.google.gson.GsonBuilder
import com.petstore.api.helper.TimeUtils
import kotlin.random.Random
/**
 * Represents an order placed in the Petstore API.
 *
 * This data class models the structure of an order, including pet ID, quantity,
 * shipping date, status, and completion flag. It also provides a method to serialize
 * the order into a JSON string.
 */
data class OrderDto(
    val id: Any? = Random.nextInt(1, 11),
    val petId: Any? = 0,
    val quantity: Any? = 0,
    val shipDate: Any? = TimeUtils.getCurrentTimestamp(),
    val status: Any? = null,
    val complete: Any? = false
) {
    fun toJsonString(): String {
        val gson = GsonBuilder()
            .create()
        return gson.toJson(this)
    }
}
