package com.petstore.api.controller

import com.petstore.api.EnvConfig
import com.petstore.api.dto.OrderDto
import com.petstore.api.dto.PetBodyDto
import io.github.oshai.kotlinlogging.KotlinLogging
import io.restassured.RestAssured
import io.restassured.builder.RequestSpecBuilder
import io.restassured.builder.ResponseSpecBuilder
import io.restassured.filter.log.LogDetail
import io.restassured.http.ContentType
import io.restassured.http.Method
import io.restassured.response.Response
import io.restassured.specification.ResponseSpecification
import org.apache.http.HttpStatus

/**
 * Central controller for interacting with the Petstore API.
 * Supports operations for pets and store orders.
 */
open class ApiController {

    private val logger = KotlinLogging.logger {}

    private val requestSpec = RequestSpecBuilder()
        .log(LogDetail.ALL)
        .setBaseUri(EnvConfig.apiUrl)
        .setContentType(ContentType.JSON)
        .addHeader("Authorization", "Bearer ${EnvConfig.apiKey}")
        .build()

    val responseSpec: ResponseSpecification = ResponseSpecBuilder()
        .log(LogDetail.ALL)
        .build()

    // Store endpoints

    fun getStoreInventory(expectedStatus: Int = HttpStatus.SC_OK): Response =
        request(Method.GET, "/store/inventory", "", expectedStatus).also {
            logger.info { "Fetched pet inventories by status" }
        }

    fun placeOrder(body: OrderDto, expectedStatus: Int = HttpStatus.SC_OK): Response =
        request(Method.POST, "/store/order", body.toJsonString(), expectedStatus).also {
            logger.info { "Placed order for petId=${body.petId}, quantity=${body.quantity}" }
        }

    fun getPurchaseOrder(orderId: Any?, expectedStatus: Int = HttpStatus.SC_OK): Response =
        request(Method.GET, "/store/order/$orderId", "", expectedStatus).also {
            logger.info { "Fetched order with ID: $orderId" }
        }

    fun deletePurchasedOrder(orderId: Any?, expectedStatus: Int = HttpStatus.SC_OK): Response =
        request(Method.DELETE, "/store/order/$orderId", "", expectedStatus).also {
            logger.info { "Deleted order with ID: $orderId" }
        }

    // Pet endpoints, not used as they are not working properly

    fun addPet(body: PetBodyDto, expectedStatus: Int = HttpStatus.SC_OK): Response =
        request(Method.POST, "/pet", body.toJsonString(), expectedStatus).also {
            logger.info { "Added pet with ID: ${body.id}" }
        }

    fun updatePet(body: PetBodyDto, expectedStatus: Int = HttpStatus.SC_OK): Response =
        request(Method.PUT, "/pet", body.toJsonString(), expectedStatus).also {
            logger.info { "Updated pet with ID: ${body.id}" }
        }

    fun getPet(petId: Int, expectedStatus: Int = HttpStatus.SC_OK): Response =
        request(Method.GET, "/pet/$petId", "", expectedStatus).also {
            logger.info { "Fetched pet with ID: $petId" }
        }

    fun deletePet(petId: Int, expectedStatus: Int = HttpStatus.SC_OK): Response =
        request(Method.DELETE, "/pet/$petId", "", expectedStatus).also {
            logger.info { "Deleted pet with ID: $petId" }
        }

    // Internal request handler

    private fun request(
        method: Method,
        path: String,
        body: String,
        expectedStatus: Int
    ): Response {
        return RestAssured
            .given()
            .spec(requestSpec)
            .apply {
                if (method in listOf(Method.POST, Method.PUT)) {
                    contentType(ContentType.JSON)
                    body(body)
                } else if (body.isNotBlank()) {
                    body(body)
                }
            }
            .request(method, path)
            .then()
            .spec(responseSpec)
            .statusCode(expectedStatus)
            .extract()
            .response()
    }
}
