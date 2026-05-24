package com.petstore.config;

/**
 * LAYER 1 — CONFIGURATION
 *
 * Enum-based environment manager.
 * Switch environments by passing -Denv=staging to Maven.
 * Default: production (petstore.swagger.io)
 */
public enum Environment {

    PRODUCTION("https://petstore.swagger.io/v2"),
    STAGING("https://staging-petstore.example.com/v2"),   // replace with real staging URL
    LOCAL("http://localhost:8080/v2");

    private final String baseUrl;

    Environment(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Resolves the active environment from the system property -Denv=<name>.
     * Falls back to PRODUCTION if not set.
     */
    public static Environment active() {
        String env = System.getProperty("env", "PRODUCTION").toUpperCase();
        try {
            return Environment.valueOf(env);
        } catch (IllegalArgumentException e) {
            System.out.println("[Config] Unknown environment '" + env + "', defaulting to PRODUCTION");
            return PRODUCTION;
        }
    }
}
