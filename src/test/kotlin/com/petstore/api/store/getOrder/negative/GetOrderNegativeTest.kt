package com.petstore.api.store.getOrder.negative

import com.petstore.api.dto.ErrorDto
import com.petstore.api.controller.ApiController
import com.petstore.api.EnvConfig
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.mapper.ObjectMapperType
import org.apache.http.HttpStatus
import org.testng.Assert.assertEquals
import org.testng.Assert.assertTrue
import org.testng.annotations.DataProvider
import org.testng.annotations.Test
import java.math.BigInteger

class GetOrderNegativeTest : ApiController() {

    @DataProvider(name = "invalidOrderIds")
    fun invalidOrderIds(): Array<Array<Any>> = arrayOf(
        arrayOf(0, 1, "error", "Order not found"),
        arrayOf(0, 1, "error", "Order not found"),
        arrayOf("any", 404, "unknown", "java.lang.NumberFormatException: For input string: \"any\""),
        arrayOf(
            BigInteger("999999999999999999999999999999999999999999999999999999999999"),
            404,
            "unknown",
            "java.lang.NumberFormatException: For input string: \"999999999999999999999999999999999999999999999999999999999999\""
        )
    )

    @Test(dataProvider = "invalidOrderIds")
    fun testGetOrderWithInvalidId_shouldReturnExpectedError(id: Any, expectedCode: Int, expectedType: String, expectedMessage: String) {
        val response = getPurchaseOrder(id, HttpStatus.SC_NOT_FOUND)
        val errorDto = response.`as`(ErrorDto::class.java, ObjectMapperType.GSON)

        assertEquals(errorDto.code, expectedCode, "[ID: $id] Expected HTTP status code $expectedCode")
        assertEquals(errorDto.type, expectedType, "[ID: $id] Expected error type '$expectedType'")
        assertEquals(errorDto.message, expectedMessage, "[ID: $id] Expected error message to match")
    }

    @Test
    fun testGetOrderWithSpecialSymbolId_shouldReturnXmlErrorResponse() {
        val response = getPurchaseOrder("'/<", HttpStatus.SC_NOT_FOUND)

        assertEquals(response.statusCode, 404, "[Special ID] Expected HTTP status code 404")

        val rawBody = response.body.asString()
        assertTrue(rawBody.contains("<apiResponse>"), "[Special ID] Expected XML structure in response")
        assertTrue(rawBody.contains("unknown"), "[Special ID] Expected error type 'unknown' in XML")
        assertTrue(rawBody.contains("null for uri"), "[Special ID] Expected error message 'null for uri' in XML")
    }

    @Test
    fun testGetOrderWithWrongMethod_shouldReturnMethodNotAllowed() {
        val orderId = 1
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .accept(ContentType.JSON)
            .log().all()
            .`when`()
            .post("/store/order/$orderId")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_METHOD_NOT_ALLOWED)
    }
}
