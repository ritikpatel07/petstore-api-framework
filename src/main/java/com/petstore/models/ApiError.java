package com.petstore.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * LAYER 2 — MODELS
 *
 * Represents the error body returned by PetStore on 4xx responses.
 * Example: { "code": 400, "type": "unknown", "message": "Invalid status value" }
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiError {
    private Integer code;
    private String type;
    private String message;
}
