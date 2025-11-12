package com.restservice.controller;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

@DisplayName("HsCode Controller Integration Tests")
class HsCodeControllerIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("Should return all HS codes when requesting public endpoint")
    void shouldReturnAllHsCodesWhenRequestingPublicEndpoint() {
        // Given
        // Test data is seeded via @Sql annotation in BaseIntegrationTest

        // When
        Response response = given().contentType(ContentType.JSON).when().get("/hscodes/public");

        // Then
        response.then().statusCode(200).body("$", notNullValue()).body("$", hasSize(greaterThan(0)))
                .body("[0].hscode", notNullValue()).body("[0].description", notNullValue());
    }

    @Test
    @DisplayName("Should return specific HS code when code exists in system")
    void shouldReturnSpecificHsCodeWhenCodeExistsInSystem() {
        // Given
        String existingHsCode = "847130";

        // When
        Response response = given().contentType(ContentType.JSON).pathParam("hscode", existingHsCode).when()
                .get("/hscodes/public/{hscode}");

        // Then
        response.then().statusCode(200).body("hscode", equalTo("847130"))
                .body("description", equalTo("Portable automatic data processing machines"))
                .body("heading", equalTo("Automatic data processing machines and units thereof")).body("category",
                        equalTo("Nuclear reactors, boilers, machinery and mechanical appliances; parts thereof"));
    }

    @Test
    @DisplayName("Should return 404 when HS code does not exist in system")
    void shouldReturn404WhenHsCodeDoesNotExistInSystem() {
        // Given
        String nonExistentHsCode = "999999";

        // When
        Response response = given().contentType(ContentType.JSON).pathParam("hscode", nonExistentHsCode).when()
                .get("/hscodes/public/{hscode}");

        // Then
        response.then().statusCode(404);
    }

    @Test
    @DisplayName("Should return HS codes when valid category and heading combination exists")
    void shouldReturnHsCodesWhenValidCategoryAndHeadingCombinationExists() {
        // Given
        String categoryCode = "85";
        String headingCode = "44";

        // When
        Response response = given().contentType(ContentType.JSON).pathParam("hscat", categoryCode)
                .pathParam("hshead", headingCode).when().get("/hscodes/public/{hscat}/{hshead}");

        // Then
        response.then().statusCode(200).body("$", hasSize(3))
                .body("[0].hscode", anyOf(equalTo("854411"), equalTo("854430"), equalTo("854449")))
                .body("[0].category", equalTo(
                        "Electrical machinery and equipment and parts thereof; sound recorders and reproducers"))
                .body("[0].heading", equalTo("Insulated wire, cable and other insulated electric conductors"));
    }

    @Test
    @DisplayName("Should return empty list when category and heading combination does not exist")
    void shouldReturnEmptyListWhenCategoryAndHeadingCombinationDoesNotExist() {
        // Given
        String nonExistentCategory = "99";
        String nonExistentHeading = "99";

        // When
        Response response = given().contentType(ContentType.JSON).pathParam("hscat", nonExistentCategory)
                .pathParam("hshead", nonExistentHeading).when().get("/hscodes/public/{hscat}/{hshead}");

        // Then
        response.then().statusCode(200).body("$", hasSize(0));
    }

    @Test
    @DisplayName("Should return matching HS codes when searching with default limit")
    void shouldReturnMatchingHsCodesWhenSearchingWithDefaultLimit() {
        // Given
        String searchQuery = "85";

        // When
        Response response = given().contentType(ContentType.JSON).queryParam("query", searchQuery).when()
                .get("/hscodes/public/search");

        // Then
        response.then().statusCode(200).body("$", notNullValue()).body("$", hasSize(greaterThan(0))).body("[0].hscode",
                containsString("85"));
    }

    @Test
    @DisplayName("Should respect custom limit when searching HS codes")
    void shouldRespectCustomLimitWhenSearchingHsCodes() {
        // Given
        String searchQuery = "85";
        int customLimit = 2;

        // When
        Response response = given().contentType(ContentType.JSON).queryParam("query", searchQuery)
                .queryParam("limit", customLimit).when().get("/hscodes/public/search");

        // Then
        response.then().statusCode(200).body("$", hasSize(lessThanOrEqualTo(customLimit)));
    }

    @Test
    @DisplayName("Should perform case-insensitive search when searching HS codes")
    void shouldPerformCaseInsensitiveSearchWhenSearchingHsCodes() {
        // Given
        String searchQuery = "telephone";
        int limit = 5;

        // When
        Response response = given().contentType(ContentType.JSON).queryParam("query", searchQuery)
                .queryParam("limit", limit).when().get("/hscodes/public/search");

        // Then
        response.then().statusCode(200).body("$", notNullValue());
    }

    @Test
    @DisplayName("Should return chapter codes when searching by chapter number")
    void shouldReturnChapterCodesWhenSearchingByChapterNumber() {
        // Given
        String chapterNumber = "85";
        int limit = 10;

        // When
        Response response = given().contentType(ContentType.JSON).queryParam("query", chapterNumber)
                .queryParam("limit", limit).when().get("/hscodes/public/search");

        // Then
        response.then().statusCode(200).body("$", hasSize(greaterThan(0))).body("[0].hscode", startsWith("85"));
    }
}
