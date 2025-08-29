package com.petstore.api.helper

import java.math.BigDecimal

object TypeUtils {

    fun Any?.toIntSafe(): Int? = when (this) {
        is Double -> this.toInt()
        is Int -> this
        is String -> this.toIntOrNull()
        is BigDecimal -> this.toInt()
        else -> null
    }
}