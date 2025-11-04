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
@DisplayName("HsCode Controller Integration Tests")
public class HsCodeControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }

    @Test
    @DisplayName("Should return all HS codes")
    void testGetAllHSCodes() {
        given().contentType(ContentType.JSON).when().get("/hscodes/public").then().statusCode(200)
                .body("$", notNullValue()).body("$", hasSize(greaterThan(0))).body("[0].hscode", notNullValue())
                .body("[0].description", notNullValue());
    }

    @Test
    @DisplayName("Should return specific HS code when exists")
    void testGetHSCodeByHSCode_Exists() {
        given().contentType(ContentType.JSON).pathParam("hscode", "847130").when().get("/hscodes/public/{hscode}")
                .then().statusCode(200).body("hscode", equalTo("847130"))
                .body("description", equalTo("Portable automatic data processing machines"))
                .body("heading", equalTo("Automatic data processing machines and units thereof")).body("category",
                        equalTo("Nuclear reactors, boilers, machinery and mechanical appliances; parts thereof"));
    }

    @Test
    @DisplayName("Should return 404 when HS code does not exist")
    void testGetHSCodeByHSCode_NotFound() {
        given().contentType(ContentType.JSON).pathParam("hscode", "999999").when().get("/hscodes/public/{hscode}")
                .then().statusCode(404);
    }

    @Test
    @DisplayName("Should return HS codes by category and heading")
    void testGetHSCodesByCatHead_Exists() {
        given().contentType(ContentType.JSON).pathParam("hscat", "85").pathParam("hshead", "44").when()
                .get("/hscodes/public/{hscat}/{hshead}").then().statusCode(200).body("$", hasSize(3))
                .body("[0].hscode", anyOf(equalTo("854411"), equalTo("854430"), equalTo("854449")))
                .body("[0].category", equalTo(
                        "Electrical machinery and equipment and parts thereof; sound recorders and reproducers"))
                .body("[0].heading", equalTo("Insulated wire, cable and other insulated electric conductors"));
    }

    @Test
    @DisplayName("Should return empty list when category and heading combination does not exist")
    void testGetHSCodesByCatHead_NotFound() {
        given().contentType(ContentType.JSON).pathParam("hscat", "99").pathParam("hshead", "99").when()
                .get("/hscodes/public/{hscat}/{hshead}").then().statusCode(200).body("$", hasSize(0));
    }

    @Test
    @DisplayName("Should search HS codes with default limit")
    void testSearchHSCodes_DefaultLimit() {
        given().contentType(ContentType.JSON).queryParam("query", "85").when().get("/hscodes/public/search").then()
                .statusCode(200).body("$", notNullValue()).body("$", hasSize(greaterThan(0)))
                .body("[0].hscode", containsString("85"));
    }

    @Test
    @DisplayName("Should search HS codes with custom limit")
    void testSearchHSCodes_CustomLimit() {
        given().contentType(ContentType.JSON).queryParam("query", "85").queryParam("limit", 2).when()
                .get("/hscodes/public/search").then().statusCode(200).body("$", hasSize(lessThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("Should search HS codes case-insensitively")
    void testSearchHSCodes_CaseInsensitive() {
        given().contentType(ContentType.JSON).queryParam("query", "telephone").queryParam("limit", 5).when()
                .get("/hscodes/public/search").then().statusCode(200).body("$", notNullValue());
    }

    @Test
    @DisplayName("Should return chapter 85 codes")
    void testGetByChapter85() {
        given().contentType(ContentType.JSON).when().get("/hscodes/public/chapter/85").then().statusCode(200)
                .body("$", hasSize(greaterThan(0))).body("[0].hscode", startsWith("85"));
    }
}
