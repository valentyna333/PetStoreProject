package com.petstore.api.store.placeOrder.negative

import com.petstore.api.dto.ErrorDto
import com.petstore.api.dto.OrderDto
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
import java.math.BigDecimal

class PlaceOrderNegativeTest : ApiController() {

    @DataProvider(name = "invalidOrderData")
    fun invalidOrderData(): Array<Array<Any?>> {
        return arrayOf(
            arrayOf(OrderDto(id = "any"), "Place order with id as string"),
            arrayOf(OrderDto(petId = "any"), "Place order with petId as string"),
            arrayOf(OrderDto(quantity = "any"), "Place order with quantity as string"),
            arrayOf(OrderDto(shipDate = "any"), "Place order with shipDate as string"),
            arrayOf(OrderDto(complete = "any"), "Place order with complete as string"),
            arrayOf(OrderDto(id = "999999999999999999999999"), "Place order with id as long number"),
            arrayOf(OrderDto(petId = "@@@@"), "Place order with petId as special symbols"),
            arrayOf(OrderDto(petId = BigDecimal("999999999999999999999999")), "Place order with petId as big number"),
            arrayOf(OrderDto(quantity = "#$%^"), "Place order with quantity as special symbols")
        )
    }

    @Test(dataProvider = "invalidOrderData")
    fun testPlaceOrderWithInvalidFields_shouldReturnInternalServerError(orderDto: OrderDto, description: String) {
        val response = placeOrder(orderDto, expectedStatus = HttpStatus.SC_INTERNAL_SERVER_ERROR)
        val errorDto = response.`as`(ErrorDto::class.java, ObjectMapperType.GSON)

        assertEquals(500, errorDto.code, "[$description] Response code should be 500")
        assertEquals("unknown", errorDto.type, "[$description] Error type should be 'unknown'")
        assertEquals("something bad happened", errorDto.message, "[$description] Error message should match expected")
    }

    @Test
    fun testAddOrderWithWrongContentType_shouldReturnBadRequestWithXmlParseError() {
        val body = """{ "id": 1, "petId": 1, "quantity": 1, "status": "placed", "complete": true }"""

        val response = RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .contentType(ContentType.XML) // Intentionally wrong
            .accept(ContentType.JSON)
            .body(body)
            .log().all()
            .`when`()
            .post("/store/order")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_BAD_REQUEST)
            .extract().response()

        val errorJson = response.jsonPath()
        val errorCode = errorJson.getInt("code")
        val errorType = errorJson.getString("type")
        val errorMessage = errorJson.getString("message")

        assertEquals(400, errorCode, "Expected error code 400 for bad request")
        assertEquals("unknown", errorType, "Expected error type to be 'unknown'")
        assertTrue(
            errorMessage.contains("javax.xml.bind.UnmarshalException") &&
                    errorMessage.contains("Content is not allowed in prolog"),
            "Expected XML parsing error in message"
        )
    }

    @Test
    fun testAddOrderWithWrongMethod_shouldReturnMethodNotAllowed() {
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .contentType(ContentType.JSON)
            .accept(ContentType.JSON)
            .log().all()
            .`when`()
            .get("/store/order")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_METHOD_NOT_ALLOWED)
    }
}
