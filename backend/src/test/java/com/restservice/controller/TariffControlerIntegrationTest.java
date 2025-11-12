package com.restservice.controller;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

@DisplayName("Tariff Controller Integration Tests")
class TariffControlerIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("Should return all tariffs with pagination when requesting public endpoint")
    void shouldReturnAllTariffsWithPaginationWhenRequestingPublicEndpoint() {
        // Given
        // Test data is seeded via @Sql annotation in BaseIntegrationTest

        // When
        Response response = given().contentType(ContentType.JSON).when().get("/tariffs/public");

        // Then
        response.then().statusCode(200).body("items", notNullValue()).body("items", hasSize(5))
                .body("items[0].id", notNullValue()).body("items[0].rate", notNullValue())
                .body("items[0].description", notNullValue());
    }

    @Test
    @DisplayName("Should return specific tariff when valid ID exists")
    void shouldReturnSpecificTariffWhenValidIdExists() {
        // Given
        int existingTariffId = 1;

        // When
        Response response = given().contentType(ContentType.JSON).pathParam("id", existingTariffId).when()
                .get("/tariffs/public/{id}");

        // Then
        response.then().statusCode(200).body("id", equalTo(1)).body("rate", equalTo(0.2f))
                .body("description", equalTo("20% tariff on specific Chinese electronics"))
                .body("type", equalTo("tariff")).body("appliesToAllHsCodes", equalTo(false))
                .body("originCountry.isocode", equalTo("CN")).body("destinationCountry.isocode", equalTo("US"));
    }

    @Test
    @DisplayName("Should return 404 when tariff ID does not exist")
    void shouldReturn404WhenTariffIdDoesNotExist() {
        // Given
        int nonExistentTariffId = 999;

        // When
        Response response = given().contentType(ContentType.JSON).pathParam("id", nonExistentTariffId).when()
                .get("/tariffs/public/{id}");

        // Then
        response.then().statusCode(404);
    }

    @Test
    @DisplayName("Should return active tariffs when filtering by specific HS code")
    void shouldReturnActiveTariffsWhenFilteringBySpecificHsCode() {
        // Given
        String hsCode = "851712";

        // When
        Response response = given().contentType(ContentType.JSON).pathParam("hsCode", hsCode).when()
                .get("/tariffs/public/active/hs/{hsCode}");

        // Then
        response.then().statusCode(200).body("$", notNullValue()).body("$", hasSize(greaterThan(0))).body("[0].hsCodes",
                notNullValue());
    }

    @Test
    @DisplayName("Should return only active tariffs when requesting active endpoint")
    void shouldReturnOnlyActiveTariffsWhenRequestingActiveEndpoint() {
        // Given
        // Test data includes both active and expired tariffs

        // When
        Response response = given().contentType(ContentType.JSON).when().get("/tariffs/active");

        // Then
        response.then().statusCode(200).body("$", notNullValue()).body("$", hasSize(4));
    }

    @Test
    @DisplayName("Should return tariffs sorted by rate in ascending order when order parameter is asc")
    void shouldReturnTariffsSortedByRateAscendingWhenOrderParameterIsAsc() {
        // Given
        String sortOrder = "asc";

        // When
        Response response = given().contentType(ContentType.JSON).queryParam("order", sortOrder).when()
                .get("/tariffs/sorted");

        // Then
        response.then().statusCode(200).body("$", hasSize(5)).body("[0].rate", lessThanOrEqualTo(0.05f))
                .body("[4].rate", greaterThanOrEqualTo(4.0f));
    }

    @Test
    @DisplayName("Should return tariffs sorted by rate in descending order when order parameter is desc")
    void shouldReturnTariffsSortedByRateDescendingWhenOrderParameterIsDesc() {
        // Given
        String sortOrder = "desc";

        // When
        Response response = given().contentType(ContentType.JSON).queryParam("order", sortOrder).when()
                .get("/tariffs/sorted");

        // Then
        response.then().statusCode(200).body("$", hasSize(5)).body("[0].rate", greaterThanOrEqualTo(4.0f))
                .body("[4].rate", lessThanOrEqualTo(0.05f));
    }

    @Test
    @DisplayName("Should return tariff insights when requesting insights endpoint")
    void shouldReturnTariffInsightsWhenRequestingInsightsEndpoint() {
        // Given
        // Test data is seeded with multiple tariffs

        // When
        Response response = given().contentType(ContentType.JSON).when().get("/tariffs/public/insights");

        // Then
        response.then().statusCode(200).body("totalTariffs", notNullValue()).body("activeTariffs", notNullValue());
    }

    @Test
    @DisplayName("Should respect pagination limit when cursor-based pagination is used")
    void shouldRespectPaginationLimitWhenCursorBasedPaginationIsUsed() {
        // Given
        int pageLimit = 2;

        // When
        Response response = given().contentType(ContentType.JSON).queryParam("limit", pageLimit).when()
                .get("/tariffs/public");

        // Then
        response.then().statusCode(200).body("items", hasSize(lessThanOrEqualTo(pageLimit))).body("hasMore",
                notNullValue());
    }

    @Test
    @DisplayName("Should return tariff with empty HS codes list when applies to all HS codes")
    void shouldReturnTariffWithEmptyHsCodesListWhenAppliesToAllHsCodes() {
        // Given
        int tariffIdApplyingToAll = 4;

        // When
        Response response = given().contentType(ContentType.JSON).pathParam("id", tariffIdApplyingToAll).when()
                .get("/tariffs/public/{id}");

        // Then
        response.then().statusCode(200).body("id", equalTo(4)).body("appliesToAllHsCodes", equalTo(true))
                .body("rate", equalTo(0.5f)).body("hsCodes", empty());
    }

    @Test
    @DisplayName("Should return tariff when type is tax")
    void shouldReturnTariffWhenTypeIsTax() {
        // Given
        int taxTariffId = 5;

        // When
        Response response = given().contentType(ContentType.JSON).pathParam("id", taxTariffId).when()
                .get("/tariffs/public/{id}");

        // Then
        response.then().statusCode(200).body("id", equalTo(5)).body("type", equalTo("tax")).body("rate",
                equalTo(0.05f));
    }

    @Test
    @DisplayName("Should return tariff with linked HS codes when tariff has specific HS code associations")
    void shouldReturnTariffWithLinkedHsCodesWhenTariffHasSpecificHsCodeAssociations() {
        // Given
        int tariffIdWithLinkedCodes = 1;

        // When
        Response response = given().contentType(ContentType.JSON).pathParam("id", tariffIdWithLinkedCodes).when()
                .get("/tariffs/public/{id}");

        // Then
        response.then().statusCode(200).body("id", equalTo(1)).body("hsCodes", hasSize(2))
                .body("hsCodes[0].hscode", anyOf(equalTo("851712"), equalTo("854411")))
                .body("hsCodes[1].hscode", anyOf(equalTo("851712"), equalTo("854411")));
    }
}
