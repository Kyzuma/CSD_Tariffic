package com.restservice.controller;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import com.restservice.config.TestSecurityConfig;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
@Sql(scripts = "/test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@DisplayName("Tariff Controller Integration Tests")
public class TariffControlerIntegrationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }

    @Test
    @DisplayName("Should return all tariffs with pagination")
    void testGetAllTariffs() {
        given().contentType(ContentType.JSON).when().get("/tariffs/public").then().statusCode(200)
                .body("items", notNullValue()).body("items", hasSize(5)).body("items[0].id", notNullValue())
                .body("items[0].rate", notNullValue()).body("items[0].description", notNullValue());
    }

    @Test
    @DisplayName("Should return specific tariff by ID")
    void testGetTariffById() {
        given().contentType(ContentType.JSON).pathParam("id", 1).when().get("/tariffs/public/{id}").then()
                .statusCode(200).body("id", equalTo(1)).body("rate", equalTo(0.2f))
                .body("description", equalTo("20% tariff on specific Chinese electronics"))
                .body("type", equalTo("tariff")).body("appliesToAllHsCodes", equalTo(false))
                .body("originCountry.isocode", equalTo("CN")).body("destinationCountry.isocode", equalTo("US"));
    }

    @Test
    @DisplayName("Should return 404 when tariff does not exist")
    void testGetTariffById_NotFound() {
        given().contentType(ContentType.JSON).pathParam("id", 999).when().get("/tariffs/public/{id}").then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Should return tariffs for specific HS code")
    void testGetTariffsByHsCode() {
        given().contentType(ContentType.JSON).pathParam("hsCode", "851712").when()
                .get("/tariffs/public/active/hs/{hsCode}").then().statusCode(200).body("$", notNullValue())
                .body("$", hasSize(greaterThan(0))).body("[0].hsCodes", notNullValue());
    }

    @Test
    @DisplayName("Should return active tariffs only")
    void testGetActiveTariffs() {
        given().contentType(ContentType.JSON).when().get("/tariffs/active").then().statusCode(200)
                .body("$", notNullValue()).body("$", hasSize(4));
    }

    @Test
    @DisplayName("Should return tariffs sorted by rate ascending")
    void testGetTariffsSortedAsc() {
        given().contentType(ContentType.JSON).queryParam("order", "asc").when().get("/tariffs/sorted").then()
                .statusCode(200).body("$", hasSize(5)).body("[0].rate", lessThanOrEqualTo(0.05f))
                .body("[4].rate", greaterThanOrEqualTo(4.0f));
    }

    @Test
    @DisplayName("Should return tariffs sorted by rate descending")
    void testGetTariffsSortedDesc() {
        given().contentType(ContentType.JSON).queryParam("order", "desc").when().get("/tariffs/sorted").then()
                .statusCode(200).body("$", hasSize(5)).body("[0].rate", greaterThanOrEqualTo(4.0f))
                .body("[4].rate", lessThanOrEqualTo(0.05f));
    }

    @Test
    @DisplayName("Should return tariff insights")
    void testGetTariffInsights() {
        given().contentType(ContentType.JSON).when().get("/tariffs/public/insights").then().statusCode(200)
                .body("totalTariffs", notNullValue()).body("activeTariffs", notNullValue());
    }

    @Test
    @DisplayName("Should handle pagination with cursor")
    void testGetTariffsWithCursor() {
        given().contentType(ContentType.JSON).queryParam("limit", 2).when().get("/tariffs/public").then()
                .statusCode(200).body("items", hasSize(lessThanOrEqualTo(2))).body("hasMore", notNullValue());
    }

    @Test
    @DisplayName("Should filter tariffs with applies_to_all_hs_codes = true")
    void testGetTariffAppliesToAll() {
        given().contentType(ContentType.JSON).pathParam("id", 4).when().get("/tariffs/public/{id}").then()
                .statusCode(200).body("id", equalTo(4)).body("appliesToAllHsCodes", equalTo(true))
                .body("rate", equalTo(0.5f)).body("hsCodes", empty());
    }

    @Test
    @DisplayName("Should return tariffs with type 'tax'")
    void testGetTariffByType() {
        given().contentType(ContentType.JSON).pathParam("id", 5).when().get("/tariffs/public/{id}").then()
                .statusCode(200).body("id", equalTo(5)).body("type", equalTo("tax")).body("rate", equalTo(0.05f));
    }

    @Test
    @DisplayName("Should verify tariff with linked HS codes")
    void testGetTariffWithLinkedHsCodes() {
        given().contentType(ContentType.JSON).pathParam("id", 1).when().get("/tariffs/public/{id}").then()
                .statusCode(200).body("id", equalTo(1)).body("hsCodes", hasSize(2))
                .body("hsCodes[0].hscode", anyOf(equalTo("851712"), equalTo("854411")))
                .body("hsCodes[1].hscode", anyOf(equalTo("851712"), equalTo("854411")));
    }
}
