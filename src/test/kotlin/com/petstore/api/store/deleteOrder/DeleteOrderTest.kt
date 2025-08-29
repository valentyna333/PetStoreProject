package com.petstore.api.store.deleteOrder

import com.petstore.api.dto.ErrorDto
import com.petstore.api.dto.OrderDto
import com.petstore.api.controller.ApiController
import com.petstore.api.EnvConfig
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.mapper.ObjectMapperType
import org.apache.http.HttpStatus
import org.testng.Assert.assertEquals
import org.testng.annotations.BeforeClass
import org.testng.annotations.Test

class DeleteOrderTest : ApiController() {

    private lateinit var expectedOrderDto: OrderDto
    private var orderId: Int = 0

    @BeforeClass
    fun createTestOrderData() {
        expectedOrderDto = OrderDto()
        val response = placeOrder(expectedOrderDto)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        orderId = orderResponse.id.toIntSafe()
    }

    @Test
    fun testDeleteOrderById_shouldReturnNotFoundOnGet() {
        deletePurchasedOrder(orderId)
        val response = getPurchaseOrder(orderId, HttpStatus.SC_NOT_FOUND)
        val errorDto = response.`as`(ErrorDto::class.java, ObjectMapperType.GSON)

        assertEquals(1, errorDto.code, "Expected error code to be 1 after deletion")
        assertEquals("error", errorDto.type, "Expected error type to be 'error'")
        assertEquals("Order not found", errorDto.message, "Expected error message to be 'Order not found'")
    }

    private fun Any?.toIntSafe(): Int =
        when (this) {
            is Double -> this.toInt()
            is Int -> this
            else -> throw IllegalArgumentException("Cannot convert $this to Int")
        }

    @Test
    fun testDeleteOrderWithoutAuthorization_shouldSucceed() {
        val orderId = 1
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .accept(ContentType.JSON)
            .log().all()
            .`when`()
            .delete("/store/order/$orderId")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_OK)
    }

    @Test
    fun testDeleteOrderWithWrongContentType_shouldSucceed() {
        val orderId = 1
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .contentType(ContentType.XML)
            .accept(ContentType.JSON)
            .log().all()
            .`when`()
            .delete("/store/order/$orderId")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_OK)
    }
}
