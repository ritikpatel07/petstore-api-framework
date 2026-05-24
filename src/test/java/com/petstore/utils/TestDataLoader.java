package com.petstore.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petstore.models.Pet;

import java.io.InputStream;
import java.util.List;

/**
 * Utility that reads JSON files from src/test/resources
 * and deserializes them into POJOs.
 */
public class TestDataLoader {

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Loads a list of Pet objects from a JSON file on the classpath.
     *
     * @param filePath relative to src/test/resources e.g. "testdata/create_pet.json"
     * @return List of Pet
     */
    public static List<Pet> loadPets(String filePath) {
        try {
            InputStream stream = TestDataLoader.class
                    .getClassLoader()
                    .getResourceAsStream(filePath);

            if (stream == null) {
                throw new RuntimeException("Test data file not found: " + filePath);
            }

            return mapper.readValue(stream, new TypeReference<List<Pet>>() {});

        } catch (Exception e) {
            throw new RuntimeException("Failed to load test data from: " + filePath, e);
        }
    }
}