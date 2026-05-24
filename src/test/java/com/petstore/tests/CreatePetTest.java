package com.petstore.tests;

import com.petstore.builders.PetRequestBuilder;
import com.petstore.models.Pet;
import com.petstore.utils.TestDataLoader;
import com.petstore.validators.ResponseValidator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

@Epic("Pet Management")
@Feature("Create Pet")
public class CreatePetTest extends BaseTest {
    // Track created pet IDs so we can clean up after each test
    private final List<Long> createdPetIds = new ArrayList<>();

    // -----------------------------------------------------------------
    // DATA PROVIDER — reads directly from the JSON file
    // -----------------------------------------------------------------
    @DataProvider(name = "petTestData")
    public Object[][] petTestData() {
        List<Pet> pets = TestDataLoader.loadPets("testdata/create_pet.json");

        return pets.stream()
                .map(pet -> new Object[]{pet})
                .toArray(Object[][]::new);
    }

    // -----------------------------------------------------------------
    // HAPPY PATH
    // -----------------------------------------------------------------
    @Test(dataProvider = "petTestData",
            description = "Create a pet and verify it is saved correctly")
    @Story("Create pet with valid data")
    @Severity(SeverityLevel.CRITICAL)
    public void createPetSuccessfully(Pet pet) {
        Response response = PetRequestBuilder.createPet(pet);

        ResponseValidator.assertPetCreatedSuccessfully(response, pet);

        // Track for cleanup
        Pet created = response.as(Pet.class);
        createdPetIds.add(created.getId());
    }

    @Test(dataProvider = "petTestData",
            description = "Created pet can be retrieved by ID")
    @Story("Created pet is retrievable")
    @Severity(SeverityLevel.CRITICAL)
    public void createdPetIsRetrievableById(Pet pet) {
        // Create
        Response createResponse = PetRequestBuilder.createPet(pet);
        Pet created = createResponse.as(Pet.class);
        createdPetIds.add(created.getId());

        // Verify it exists
        ResponseValidator.assertPetExistsById(created.getId());
    }

    // -----------------------------------------------------------------
    // NEGATIVE PATH
    // -----------------------------------------------------------------

    @Test(description = "Creating a pet with empty name returns 400")
    @Story("Invalid pet rejected")
    @Severity(SeverityLevel.NORMAL)
    public void createPetWithEmptyNameFails() {
        Pet invalid = Pet.builder()
                .id(999999L)
                .name("")
                .status("available")
                .photoUrls(List.of("https://example.com/photo.jpg"))
                .build();

        Response response = PetRequestBuilder.createPet(invalid);

        // Petstore returns 400 for invalid input
        ResponseValidator.assertErrorMessage(response, "Invalid");
    }

    // -----------------------------------------------------------------
    // CLEANUP — delete created pets after each test
    // -----------------------------------------------------------------

    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        createdPetIds.forEach(id -> {
            try {
                PetRequestBuilder.deletePet(id);
                System.out.println("[Cleanup] Deleted pet ID: " + id);
            } catch (Exception e) {
                System.out.println("[Cleanup] Could not delete pet ID: " + id);
            }
        });
        createdPetIds.clear();
    }
}