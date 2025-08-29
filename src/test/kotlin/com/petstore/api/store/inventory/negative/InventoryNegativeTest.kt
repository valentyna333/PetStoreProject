package com.petstore.api.store.inventory.negative

import com.petstore.api.controller.ApiController
import com.petstore.api.EnvConfig
import io.restassured.RestAssured
import io.restassured.http.ContentType
import org.apache.http.HttpStatus
import org.testng.annotations.Test

class InventoryNegativeTest : ApiController() {

    @Test
    fun testPostInventory_shouldReturnMethodNotAllowed() {
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .contentType(ContentType.JSON)
            .accept(ContentType.JSON)
            .log().all()
            .`when`()
            .post("/store/inventory")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_METHOD_NOT_ALLOWED)
            .extract().response()
    }
}