# PetStore API Validation Framework

A modular, layered REST API test framework built with **Rest Assured + TestNG + Maven + Java 11**.

---

## Architecture: 4-Layer Design

```
┌─────────────────────────────────────────────────────┐
│  LAYER 4 — TESTS                                    │
│  FindPetsByStatusTest, BaseTest                     │
│  Business-readable scenarios. No HTTP mechanics.    │
├─────────────────────────────────────────────────────┤
│  LAYER 3 — BUILDERS & VALIDATORS                    │
│  PetRequestBuilder  │  ResponseValidator            │
│  How to call APIs   │  Reusable assertion blocks    │
├─────────────────────────────────────────────────────┤
│  LAYER 2 — MODELS                                   │
│  Pet, ApiError — Jackson POJOs matching API schema  │
├─────────────────────────────────────────────────────┤
│  LAYER 1 — CONFIG                                   │
│  Environment, SpecFactory                           │
│  Base URI, headers, timeouts — defined once         │
└─────────────────────────────────────────────────────┘
```

---

## Quick Start

**Prerequisites**: Java 11+, Maven 3.8+

```bash
# Clone and run all tests
mvn test

# Run against staging
mvn test -Denv=staging

# Run only smoke tests
mvn test -Dgroups=smoke

# Generate Allure report
mvn allure:serve
```

---

## Project Structure

```
src/
├── main/java/com/petstore/
│   ├── config/
│   │   ├── Environment.java     # Env enum (prod/staging/local)
│   │   └── SpecFactory.java     # RestAssured request/response specs
│   └── models/
│       ├── Pet.java             # Pet POJO (Lombok + Jackson)
│       └── ApiError.java        # Error response POJO
│
└── test/java/com/petstore/
    ├── builders/
    │   └── PetRequestBuilder.java   # All API calls live here
    ├── validators/
    │   └── ResponseValidator.java   # Reusable assertion blocks
    └── tests/
        ├── BaseTest.java            # @BeforeSuite setup
        └── FindPetsByStatusTest.java # Test scenarios
```

---

## Test Scenarios Covered

| # | Scenario | Type | Severity |
|---|----------|------|----------|
| 1 | Available pets have correct status | Happy Path | Critical |
| 2 | Pending pets have correct status | Happy Path | Normal |
| 3 | Sold pets have correct status | Happy Path | Normal |
| 4 | Each pet has required fields | Contract | Critical |
| 5 | Response time under 5s | SLA | Normal |
| 6 | All valid statuses → 200 (data-driven) | Data-Driven | Critical |
| 7 | Invalid status → 400 | Negative | Critical |
| 8 | Empty status → 400 | Negative | Normal |
| 9 | Case-sensitive status → 400 | Edge Case | Minor |

---

## Adding a New Endpoint

1. **Model**: Add POJO to `src/main/java/com/petstore/models/`
2. **Builder**: Add a method to `PetRequestBuilder` (or create a new Builder class)
3. **Validator**: Add reusable assertions to `ResponseValidator`
4. **Test**: Create a new test class extending `BaseTest`
5. **Suite**: Register the test class in `testng.xml`

---

## Key Design Decisions

| Decision | Reason |
|---|---|
| `SpecFactory` singleton specs | Base URI and headers defined once; all tests inherit |
| Builders separate from Tests | HTTP mechanics don't bleed into test assertions |
| Named validators | Test reports show business intent, not `assertThat()` chains |
| `@JsonIgnoreProperties` on models | New API fields don't break existing tests |
| `-Denv` system property | Same tests run in CI against any environment |
