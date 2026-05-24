package com.petstore.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static org.hamcrest.Matchers.lessThan;

/**
 * LAYER 1 — CONFIGURATION
 *
 * Central factory for RestAssured request/response specifications.
 * All tests reuse these specs — no repetition of base URL, headers, or timeouts.
 *
 * Usage in tests:
 *   given(SpecFactory.request())
 *       .queryParam("status", "available")
 *   .when()
 *       .get("/pet/findByStatus")
 *   .then()
 *       .spec(SpecFactory.expect200());
 */
public class SpecFactory {

    private static final long RESPONSE_TIME_LIMIT_MS = 5000L;

    /**
     * Base request spec: sets base URI, content type, and logs on failure.
     */
    public static RequestSpecification request() {
        return new RequestSpecBuilder()
                .setBaseUri(Environment.active().getBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .build();
    }

    /**
     * Expect HTTP 200 + response time under the global threshold.
     */
    public static ResponseSpecification expect200() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(RESPONSE_TIME_LIMIT_MS))
                .build();
    }

    /**
     * Expect HTTP 400 — used for negative / bad-input test cases.
     */
    public static ResponseSpecification expect400() {
        return new ResponseSpecBuilder()
                .expectStatusCode(400)
                .build();
    }

    /**
     * Expect HTTP 404 — used for not-found test cases.
     */
    public static ResponseSpecification expect404() {
        return new ResponseSpecBuilder()
                .expectStatusCode(404)
                .build();
    }
}
