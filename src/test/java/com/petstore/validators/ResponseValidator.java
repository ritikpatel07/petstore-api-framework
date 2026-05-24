package com.petstore.validators;

import com.petstore.builders.PetRequestBuilder;
import com.petstore.models.Pet;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.Arrays;
import java.util.List;

/**
 * LAYER 3 — VALIDATORS
 *
 * Reusable, named assertion blocks.
 * Tests call these instead of inline assertThat() chains —
 * keeping test methods readable and business-intent-focused.
 *
 * Each method documents WHAT it validates (business rule),
 * not HOW (implementation detail).
 */
public class ResponseValidator {

    /**
     * Every pet in the list must carry the requested status.
     * Protects against the API silently returning off-filter results.
     */
    public static void assertAllPetsHaveStatus(List<Pet> pets, String expectedStatus) {
        Assert.assertFalse(pets.isEmpty(),
                "Response should not be empty for status: " + expectedStatus);

        pets.forEach(pet ->
                Assert.assertEquals(
                        pet.getStatus(),
                        expectedStatus,
                        "Pet ID " + pet.getId() + " has unexpected status"
                )
        );
    }

    /**
     * Every pet must have the required fields populated.
     * The API contract guarantees id, name, and status are always present.
     */
    public static void assertPetStructureIsValid(Pet pet) {
        Assert.assertNotNull(pet.getId(),       "Pet.id must not be null");
        Assert.assertNotNull(pet.getName(),     "Pet.name must not be null");
        Assert.assertNotNull(pet.getStatus(),   "Pet.status must not be null");
        Assert.assertNotNull(pet.getPhotoUrls(),"Pet.photoUrls must not be null");

        // Status must be one of the three valid enum values
        List<String> validStatuses = Arrays.asList("available", "pending", "sold");
        Assert.assertTrue(
                validStatuses.contains(pet.getStatus()),
                "Pet.status '" + pet.getStatus() + "' is not a valid value"
        );
    }

    /**
     * Response time check — separately named so test reports
     * clearly attribute any SLA breach.
     */
    public static void assertResponseTimeUnder(Response response, long thresholdMs) {
        long actualMs = response.getTime();
        Assert.assertTrue(
                actualMs < thresholdMs,
                "Response time " + actualMs + "ms exceeded threshold of " + thresholdMs + "ms"
        );
    }

    /**
     * Validates the 400 error body shape for invalid-status requests.
     */
    public static void assertErrorMessage(Response response, String expectedMessageFragment) {
        String message = response.jsonPath().getString("message");
        Assert.assertNotNull(message, "Error response must include a 'message' field");
        Assert.assertTrue(
                message.toLowerCase().contains(expectedMessageFragment.toLowerCase()),
                "Expected error message to contain '" + expectedMessageFragment
                + "' but got: '" + message + "'"
        );
    }

    /**
     * Validates the created pet matches what was sent in the request.
     */
    public static void assertPetCreatedSuccessfully(Response response, Pet requestPet) {
        Assert.assertEquals(response.getStatusCode(), 200,
                "Expected 200 on pet creation");

        Pet created = response.as(Pet.class);

        Assert.assertEquals(created.getName(), requestPet.getName(),
                "Created pet name mismatch");
        Assert.assertEquals(created.getStatus(), requestPet.getStatus(),
                "Created pet status mismatch");
        Assert.assertNotNull(created.getId(),
                "Created pet should have an ID");
    }

    /**
     * Validates the created pet can be retrieved by ID (end-to-end check).
     */
    public static void assertPetExistsById(long petId) {
        Response response = PetRequestBuilder.getPetById(petId);
        Assert.assertEquals(response.getStatusCode(), 200,
                "Pet with ID " + petId + " should exist after creation");
    }
}
