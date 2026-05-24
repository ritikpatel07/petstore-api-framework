package com.petstore.builders;

import com.petstore.config.SpecFactory;
import com.petstore.models.Pet;
import io.restassured.response.Response;

import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * LAYER 3 — REQUEST BUILDERS
 *
 * Fluent builder that encapsulates how each PetStore endpoint is called.
 * Tests describe intent ("find available pets") — not HTTP mechanics.
 *
 * Adding a new query param, auth header, or retry logic?
 * Change it here once. All tests pick it up automatically.
 */
public class PetRequestBuilder {

    /**
     * GET /pet/findByStatus?status={status}
     * Returns the raw Response for flexible assertions.
     */
    public static Response findByStatus(String status) {
        return given()
                .spec(SpecFactory.request())
                .queryParam("status", status)
                .when()
                .get("/pet/findByStatus")
                .then()
                .extract()
                .response();
    }

    /**
     * GET /pet/{id}
     */
    public static Response getPetById(long petId) {
        return given()
                .spec(SpecFactory.request())
                .pathParam("id", petId)
                .when()
                .get("/pet/{id}")
                .then()
                .extract()
                .response();
    }

    /**
     * POST /pet — creates a new pet.
     */
    public static Response createPet(Pet pet) {
        return given()
                .spec(SpecFactory.request())
                .body(pet)
                .when()
                .post("/pet")
                .then()
                .extract()
                .response();
    }

    /**
     * DELETE /pet/{id}
     */
    public static Response deletePet(long petId) {
        return given()
                .spec(SpecFactory.request())
                .pathParam("id", petId)
                .when()
                .delete("/pet/{id}")
                .then()
                .extract()
                .response();
    }

    // -------------------------------------------------------
    // Convenience deserialization helpers
    // -------------------------------------------------------

    /**
     * Calls findByStatus and immediately deserializes the body into a List<Pet>.
     */
    public static List<Pet> findByStatusAsPets(String status) {
        return findByStatus(status)
                .jsonPath()
                .getList(".", Pet.class);
    }
}
