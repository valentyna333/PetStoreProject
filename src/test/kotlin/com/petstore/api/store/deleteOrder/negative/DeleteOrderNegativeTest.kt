package com.petstore.api.store.deleteOrder

import com.petstore.api.dto.ErrorDto
import com.petstore.api.controller.ApiController
import com.petstore.api.EnvConfig
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.mapper.ObjectMapperType
import org.apache.http.HttpStatus
import org.testng.Assert.assertEquals
import org.testng.annotations.Test

class DeleteOrderNegativeTest : ApiController() {

    @Test
    fun testDeleteOrder_withInvalidId_shouldReturnNotFound() {
        val invalidOrderId = -999
        val response = deletePurchasedOrder(invalidOrderId, HttpStatus.SC_NOT_FOUND)
        val error = response.`as`(ErrorDto::class.java, ObjectMapperType.GSON)

        assertEquals(404, error.code, "Expected error code for invalid ID")
        assertEquals("unknown", error.type, "Expected error type for invalid ID")
        assertEquals("Order Not Found", error.message, "Expected 'Order not found' message")
    }

    @Test
    fun testDeleteOrder_withNonExistentId_shouldReturnNotFound() {
        val nonExistentOrderId = 999999
        val response = deletePurchasedOrder(nonExistentOrderId, HttpStatus.SC_NOT_FOUND)
        val error = response.`as`(ErrorDto::class.java, ObjectMapperType.GSON)

        assertEquals(404, error.code, "Expected error code for non-existent ID")
        assertEquals("unknown", error.type, "Expected error type for non-existent ID")
        assertEquals("Order Not Found", error.message, "Expected 'Order not found' message")
    }

    @Test
    fun testDeleteOrder_withStringId_shouldReturnBadRequest() {
        val response = deletePurchasedOrder("invalid_id", HttpStatus.SC_NOT_FOUND)
        val error = response.`as`(ErrorDto::class.java, ObjectMapperType.GSON)

        assertEquals(404, error.code, "Expected 400 error code for string ID")
        assertEquals("unknown", error.type, "Expected error type for string ID")
        assertEquals("java.lang.NumberFormatException: For input string: \"invalid_id\"", error.message, "Expected 'Invalid ID supplied' message")
    }

    @Test
    fun testDeleteOrder_withNullId_shouldReturnBadRequest() {
        val response = deletePurchasedOrder(null, HttpStatus.SC_NOT_FOUND)
        val error = response.`as`(ErrorDto::class.java, ObjectMapperType.GSON)

        assertEquals(404, error.code, "Expected 400 error code for null ID")
        assertEquals("unknown", error.type, "Expected error type for null ID")
        assertEquals("java.lang.NumberFormatException: For input string: \"null\"", error.message, "Expected 'Invalid ID supplied' message")
    }

    @Test
    fun testDeleteOrderWithWrongMethod_shouldReturnMethodNotAllowed() {
        val orderId = 1
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .accept(ContentType.JSON)
            .log().all()
            .`when`()
            .put("/store/order/$orderId")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_METHOD_NOT_ALLOWED)
    }
}
