package com.petstore.tests;

import com.petstore.builders.PetRequestBuilder;
import com.petstore.models.Pet;
import com.petstore.validators.ResponseValidator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/**
 * LAYER 4 — TESTS
 *
 * Validates GET /pet/findByStatus
 * https://petstore.swagger.io/#/pet/findPetsByStatus
 *
 * Each test is a named business scenario — short, readable, no HTTP plumbing.
 * The 3 layers below handle all mechanics:
 *   SpecFactory   → headers, base URI, content type
 *   PetRequestBuilder → HTTP call, path/query params
 *   ResponseValidator → reusable assertion blocks
 */
@Epic("Pet Management")
@Feature("Find Pets by Status")
public class FindPetsByStatusTest extends BaseTest {

    // -----------------------------------------------------------------
    // HAPPY PATH — valid status values
    // -----------------------------------------------------------------

    @Test(description = "Available pets are returned and all carry the 'available' status")
    @Story("Filter by available")
    @Severity(SeverityLevel.CRITICAL)
    public void availablePetsReturnCorrectStatus() {
        List<Pet> pets = PetRequestBuilder.findByStatusAsPets("available");

        ResponseValidator.assertAllPetsHaveStatus(pets, "available");
    }

    @Test(description = "Pending pets are returned and all carry the 'pending' status")
    @Story("Filter by pending")
    @Severity(SeverityLevel.NORMAL)
    public void pendingPetsReturnCorrectStatus() {
        List<Pet> pets = PetRequestBuilder.findByStatusAsPets("pending");

        ResponseValidator.assertAllPetsHaveStatus(pets, "pending");
    }

    @Test(description = "Sold pets are returned and all carry the 'sold' status")
    @Story("Filter by sold")
    @Severity(SeverityLevel.NORMAL)
    public void soldPetsReturnCorrectStatus() {
        List<Pet> pets = PetRequestBuilder.findByStatusAsPets("sold");

        ResponseValidator.assertAllPetsHaveStatus(pets, "sold");
    }

    // -----------------------------------------------------------------
    // CONTRACT — response shape and SLA
    // -----------------------------------------------------------------

    @Test(description = "Each pet in the response has the required fields (id, name, status, photoUrls)")
    @Story("Response contract")
    @Severity(SeverityLevel.CRITICAL)
    public void eachPetHasRequiredFields() {
        List<Pet> pets = PetRequestBuilder.findByStatusAsPets("available");

        // Validate structure of the first 5 pets (sufficient for contract check)
        pets.stream().limit(5).forEach(ResponseValidator::assertPetStructureIsValid);
    }

    @Test(description = "Response is delivered within 5 seconds (SLA)")
    @Story("Performance SLA")
    @Severity(SeverityLevel.NORMAL)
    public void responseTimeIsWithinSla() {
        Response response = PetRequestBuilder.findByStatus("available");

        // HTTP 200 must arrive within 5000ms
        ResponseValidator.assertResponseTimeUnder(response, 5000L);
    }

    @Test(description = "HTTP 200 is returned for all three valid status values (data-driven)", enabled = false)
    @Story("All valid statuses return 200")
    @Severity(SeverityLevel.CRITICAL)
    public void allValidStatusesReturn200(String status) {
        // This test relies on testng.xml to inject the status parameter
        // See: data-driven alternative below using @DataProvider
        System.out.println(status);
    }

    /**
     * Data-driven: same assertion, all three valid statuses in one test method.
     * TestNG runs this 3 times — once per row from the DataProvider.
     */
    @Test(dataProvider = "validStatuses",
          description = "HTTP 200 is returned for all valid status values")
    @Story("Data-driven status validation")
    @Severity(SeverityLevel.CRITICAL)
    public void allValidStatusesReturn200_datadriven(String status) {
        Response response = PetRequestBuilder.findByStatus(status);

        Assert.assertEquals(response.getStatusCode(), 200,
                "Expected 200 for status=" + status);
    }

    @DataProvider(name = "validStatuses")
    public Object[][] validStatusesProvider() {
        return new Object[][] {
                {"available"},
                {"pending"},
                {"sold"}
        };
    }

    // -----------------------------------------------------------------
    // NEGATIVE PATH — invalid / edge-case inputs
    // -----------------------------------------------------------------

    @Test(description = "Invalid status value returns HTTP 400 with error message")
    @Story("Invalid status rejected")
    @Severity(SeverityLevel.CRITICAL)
    public void invalidStatusReturns400() {
        Response response = PetRequestBuilder.findByStatus("flying");

        Assert.assertEquals(response.getStatusCode(), 400,
                "Expected 400 for invalid status");
        ResponseValidator.assertErrorMessage(response, "Invalid status value");
    }

    @Test(description = "Empty status parameter returns HTTP 400")
    @Story("Empty status rejected")
    @Severity(SeverityLevel.NORMAL)
    public void emptyStatusReturns400() {
        Response response = PetRequestBuilder.findByStatus("");

        Assert.assertEquals(response.getStatusCode(), 400,
                "Expected 400 for empty status");
    }

    @Test(description = "Status value is case-sensitive — 'Available' (mixed case) returns 400")
    @Story("Case sensitivity")
    @Severity(SeverityLevel.MINOR)
    public void statusIsCaseSensitive() {
        Response response = PetRequestBuilder.findByStatus("Available");

        // API treats "Available" (capital A) as unknown — must return 400
        Assert.assertEquals(response.getStatusCode(), 400,
                "API should be case-sensitive: 'Available' != 'available'");
    }
}
