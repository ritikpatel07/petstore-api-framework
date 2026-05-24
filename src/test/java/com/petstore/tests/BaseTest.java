package com.petstore.tests;

import com.petstore.config.Environment;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import org.testng.annotations.BeforeSuite;

/**
 * LAYER 4 — TEST BASE
 *
 * All test classes extend this.
 * Centralises one-time setup: RestAssured base URI, logging filters,
 * and Allure request/response capture.
 *
 * TestNG lifecycle: @BeforeSuite runs once before all test classes.
 */
public class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void setUpSuite() {
        // Resolve active environment (default: PRODUCTION)
        Environment env = Environment.active();
        RestAssured.baseURI = env.getBaseUrl();

        // Attach every request + response to the Allure report
        RestAssured.filters(new AllureRestAssured());

        System.out.println("========================================");
        System.out.println("  Environment : " + env.name());
        System.out.println("  Base URI    : " + env.getBaseUrl());
        System.out.println("========================================");
    }
}
