package com.petstore.api.store.inventory

import com.petstore.api.controller.ApiController
import com.petstore.api.EnvConfig
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.mapper.ObjectMapperType
import org.apache.http.HttpStatus
import org.testng.Assert.assertEquals
import org.testng.Assert.assertTrue
import org.testng.annotations.Test

class InventoryTest : ApiController() {

    //Smoke checks only
    @Test
    fun testGetInventory_shouldReturnStatus200() {
        val response = getStoreInventory()
        assertEquals(200, response.statusCode, "Expected HTTP 200 OK")
    }

    @Test
    fun testGetInventory_shouldReturnValidJsonMap() {
        val inventory = getStoreInventory().`as`(Map::class.java, ObjectMapperType.GSON)
        assertTrue(inventory.isNotEmpty(), "Inventory response should not be empty")
        inventory.forEach { (key, value) ->
            assertTrue(key is String, "Key should be a string")
            assertTrue(value is Number && value.toInt() >= 0, "Value should be a non-negative integer")
        }
    }

    @Test
    fun testGetInventory_shouldContainExpectedKeys() {
        val inventory = getStoreInventory().`as`(Map::class.java, ObjectMapperType.GSON)
        val expectedKeys = listOf("pending", "sold", "available")
        expectedKeys.forEach { key ->
            assertTrue(inventory.containsKey(key), "Expected key '$key' not found")
        }
    }

    @Test
    fun testGetInventoryWithoutAuthorization_shouldSucceed() {
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .contentType(ContentType.JSON)
            .accept(ContentType.JSON)
            .log().all()
            .`when`()
            .get("/store/inventory")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_OK)
    }

    @Test
    fun testGetInventoryWithXmlContentType_shouldSucceed() {
        RestAssured
            .given()
            .baseUri(EnvConfig.apiUrl)
            .contentType(ContentType.XML)
            .accept(ContentType.JSON)
            .log().all()
            .`when`()
            .get("/store/inventory")
            .then()
            .log().all()
            .statusCode(HttpStatus.SC_OK)
    }

    // Thats the way how it should be, but addPet endpoint, unfortunately, does not work properly

    //        private lateinit var petBody: PetBody
    //        private var petId: Long = -1
    //        private lateinit var petStatus: PetStatus
    //        private var previousQty: Int = 0
    //
    //        @BeforeEach
    //        fun setup() {
    //            petStatus = PetStatus.IN_INVENTORY
    //            petBody = PetBody(status = petStatus.value)
    //
    //            // Get inventory before creating pet
    //            val inventoryResponse = getStoreInventory()
    //            previousQty = getStatusEntryValue(petStatus, inventoryResponse.asString())
    //
    //            // Create pet
    //            val createPetResponse = addPet(petBody)
    //            val petResponse = createPetResponse.`as`(PetBody::class.java, ObjectMapperType.GSON)
    //            petId = petResponse.id!!
    //        }
    //
    //        @AfterEach
    //        fun teardown() {
    //            deletePet(petId)
    //        }
    //
    //        @Test
    //        fun testInventoryShouldIncreaseAfterPetCreation() {
    //            val response = getStoreInventory()
    //            val actualPetStatusCount = getStatusEntryValue(petStatus, response.asString())
    //            Assertions.assertEquals(
    //                previousQty + 1,
    //                actualPetStatusCount,
    //                "Expected petStatusCount to be greater than previousQty"
    //            )
    //        }
    //
    //        // Utility method to extract status count from inventory JSON
    //        fun getStatusEntryValue(statusEntry: PetStatus = PetStatus.AVAILABLE, jsonString: String): Int {
    //            val jsonObject = JSONObject(jsonString)
    //            return jsonObject.optInt(statusEntry.value, 0)
    //        }
}
