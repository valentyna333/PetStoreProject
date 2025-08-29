package com.petstore.api.dto

data class ErrorDto(
    val code: Int,
    val type: String,
    val message: String
)