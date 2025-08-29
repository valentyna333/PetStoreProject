package com.petstore.api.store.placeOrder

import com.petstore.api.dto.OrderDto
import com.petstore.api.controller.ApiController
import com.petstore.api.EnvConfig
import com.petstore.api.helper.TimeUtils
import com.petstore.api.helper.TypeUtils.toIntSafe
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.mapper.ObjectMapperType
import org.apache.http.HttpStatus
import org.testng.Assert.assertEquals
import org.testng.Assert.assertFalse
import org.testng.Assert.assertNull
import org.testng.Assert.assertTrue
import org.testng.annotations.AfterClass
import org.testng.annotations.Test
import java.math.BigDecimal
import kotlin.random.Random

class PlaceOrderTest : ApiController() {

    private val createdOrderIds = mutableListOf<Any>()

    @AfterClass
    fun deleteTestOrderData() {
        createdOrderIds.forEach { id ->
            //TODO: here is a defect as some orders are not found
           deletePurchasedOrder(id)
        }
    }

    private fun trackOrderId(id: Any?) {
        if (id != null && id != 0) {
            val normalizedId = when (id) {
                is Double -> BigDecimal(id).toPlainString()
                is BigDecimal -> id.toPlainString()
                else -> id.toString()
            }
            createdOrderIds.add(normalizedId)
        }
    }

    @Test
    fun placeOrder_withRandomId_shouldSucceed() {
        val orderRequest = OrderDto(Random.nextInt(1000, 2000))
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        validateOrderResponse(orderResponse, orderRequest)
    }

    @Test
    fun placeOrder_withMissingId_shouldGenerateLargeId() {
        val orderRequest = OrderDto(id = null)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        val expectedMinId = BigDecimal("7000000000000000000")
        val actualId = BigDecimal(orderResponse.id.toString())
        assertTrue(actualId > expectedMinId, "Generated ID should be greater than expected minimum")
    }

    @Test
    fun placeOrder_withMissingPetId_shouldDefaultToZero() {
        val orderRequest = OrderDto(petId = null)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        assertEquals(0, orderResponse.petId.toIntSafe(), "Pet ID should default to 0 when missing")
    }

    @Test
    fun placeOrder_withMissingStatus_shouldReturnNull() {
        val orderRequest = OrderDto(status = null)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        assertNull(orderResponse.status, "Status should be null when not provided")
    }

    @Test
    fun placeOrder_withNumericComplete_shouldConvertToTrue() {
        val orderRequest = OrderDto(complete = 123)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        assertTrue(orderResponse.complete as Boolean, "Complete should be true when numeric value is provided")
    }

    @Test
    fun placeOrder_withMissingComplete_shouldDefaultToFalse() {
        val orderRequest = OrderDto(complete = null)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        assertFalse(orderResponse.complete as Boolean, "Complete should default to false when missing")
    }

    @Test
    fun placeOrder_withNumericStatus_shouldConvertToString() {
        val orderRequest = OrderDto(status = 123)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        assertEquals("123", orderResponse.status, "Numeric status should be converted to string")
    }

    @Test
    fun placeOrder_withNumericShipDate_shouldConvertToEpoch() {
        val orderRequest = OrderDto(shipDate = 1)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        assertEquals("1970-01-01T00:00:00.001+0000", orderResponse.shipDate, "ShipDate should match epoch format")
    }

    @Test
    fun placeOrder_withPastShipDate_shouldSucceed() {
        val orderRequest = OrderDto(shipDate = TimeUtils.getPastTimestamp())
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        validateOrderResponse(orderResponse, orderRequest)
    }

    @Test
    fun placeOrder_withMissingQuantity_shouldDefaultToZero() {
        val orderRequest = OrderDto(quantity = null)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        assertEquals(0, orderResponse.quantity.toIntSafe(), "Quantity should default to 0 when missing")
    }

    @Test
    fun placeOrder_withNullShipDate_shouldExcludeField() {
        val orderRequest = OrderDto(shipDate = null)
        val response = placeOrder(orderRequest)
        val responseString = response.body.asString()
        assertFalse(responseString.contains("\"shipDate\""), "ShipDate should not appear in response JSON")
    }

    @Test
    fun placeOrder_withNullComplete_shouldDefaultToFalse() {
        val orderRequest = OrderDto(complete = null)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        assertFalse(orderResponse.complete as Boolean, "Complete should default to false when null")
    }

    @Test
    fun placeOrder_withSpecialCharactersInStatus_shouldPreserveValue() {
        val specialStatus = "!@#\$%^&*()_+{}|:\"<>?"
        val orderRequest = OrderDto(status = specialStatus)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        assertEquals(specialStatus, orderResponse.status, "Special characters in status should be preserved")
    }

    @Test
    fun placeOrder_withLongStatusString_shouldPreserveValue() {
        val longStatus = "x".repeat(1000)
        val orderRequest = OrderDto(status = longStatus)
        val response = placeOrder(orderRequest)
        val orderResponse = response.`as`(OrderDto::class.java, ObjectMapperType.GSON)
        trackOrderId(orderResponse.id)
        assertEquals(longStatus, orderResponse.status, "Long status string should be preserved")
    }

    @Test
    fun testAddOrderWithoutAuthorization_shouldSucceed() {
        val body = """{ "id": 1, "petId": 1, "quantity": 1, "status": "placed", "complete": true }"""
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .contentType(ContentType.JSON)
            .accept(ContentType.JSON)
            .body(body)
            .log().all()
            .`when`()
            .post("/store/order")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_OK)
    }

    private fun validateOrderResponse(expected: OrderDto, actual: OrderDto) {
        val actualPetId = actual.petId.toIntSafe()
        val actualQuantity = actual.quantity.toIntSafe()

        assertTrue(actualPetId!! >= 0, "Pet ID should be non-negative")
        assertTrue(actualQuantity!! >= 0, "Quantity should be non-negative")

        assertEquals(expected.id.toIntSafe(), actual.id.toIntSafe(), "Order ID should match expected value")
        assertEquals(expected.petId.toIntSafe(), actualPetId, "Pet ID should match expected value")
        assertEquals(expected.quantity.toIntSafe(), actualQuantity, "Quantity should match expected value")
        assertEquals(expected.shipDate, TimeUtils.formatUtcToOffset(actual.shipDate as String), "ShipDate should match expected format")
        assertEquals(expected.status, actual.status, "Status should match expected value")
        assertEquals(expected.complete, actual.complete, "Complete flag should match expected value")
    }
}
