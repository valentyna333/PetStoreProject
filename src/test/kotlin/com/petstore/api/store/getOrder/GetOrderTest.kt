package com.petstore.api.store.getOrder

import com.petstore.api.dto.OrderDto
import com.petstore.api.controller.ApiController
import com.petstore.api.EnvConfig
import com.petstore.api.helper.TypeUtils.toIntSafe
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.mapper.ObjectMapperType
import org.apache.http.HttpStatus
import org.testng.Assert.assertEquals
import org.testng.Assert.assertTrue
import org.testng.annotations.AfterClass
import org.testng.annotations.BeforeClass
import org.testng.annotations.Test
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class GetOrderTest : ApiController() {

    private lateinit var expectedOrderDto: OrderDto
    private var orderId: Int = 0

    @BeforeClass
    fun createTestOrderData() {
        expectedOrderDto = OrderDto()
        val response = placeOrder(expectedOrderDto)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        orderId = orderResponse.id.toIntSafe()!!
    }

    @AfterClass
    fun deleteTestOrderData() {
        deletePurchasedOrder(orderId)
    }

    @Test
    fun testGetOrderById_shouldReturnExpectedOrderDetails() {
        val response = getPurchaseOrder(orderId)
        val actualOrderDto = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        validateOrderResponse(expectedOrderDto, actualOrderDto)
    }

    @Test
    fun testGetOrderWithoutAuthorization_shouldSucceed() {
        val orderId = 1
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .accept(ContentType.JSON)
            .log().all()
            .`when`()
            .get("/store/order/$orderId")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_OK)
    }

    @Test
    fun testGetOrderWithWrongContentType_shouldSucceed() {
        val orderId = 1
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .contentType(ContentType.XML)
            .accept(ContentType.JSON)
            .log().all()
            .`when`()
            .get("/store/order/$orderId")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_OK)
    }

    private fun validateOrderResponse(expected: OrderDto, actual: OrderDto) {
        val actualShipDate = actual.shipDate?.toString()
        val actualPetId = actual.petId.toIntSafe()
        val actualQuantity = actual.quantity.toIntSafe()

        assertTrue(actualPetId!! >= 0, "Pet ID should be non-negative")
        assertTrue(actualQuantity!! >= 0, "Quantity should be non-negative")

        assertEquals(expected.id.toIntSafe(), actual.id.toIntSafe(), "Order ID should match expected value")
        assertEquals(expected.petId.toIntSafe(), actualPetId, "Pet ID should match expected value")
        assertEquals(expected.quantity.toIntSafe(), actualQuantity, "Quantity should match expected value")

        assertTrue(!actualShipDate.isNullOrBlank(), "Ship Date should not be blank")
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ")
        try {
            val parsedDate = LocalDateTime.parse(actualShipDate, formatter)
            assertTrue(parsedDate.year >= 2023, "Ship Date should not be in the distant past")
        } catch (e: DateTimeParseException) {
            throw AssertionError("Ship Date format is invalid: '$actualShipDate'")
        }

        assertEquals(expected.status, actual.status, "Status should match expected value")
        assertEquals(expected.complete, actual.complete, "Complete flag should match expected value")
    }
}
