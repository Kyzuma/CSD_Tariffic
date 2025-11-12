package com.restservice.controller;

import static org.hamcrest.Matchers.notNullValue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

/**
 * Security Integration Tests
 *
 * These tests validate that the security configuration properly protects
 * endpoints: 1. Public endpoints (e.g., /hscodes/public) are accessible without
 * authentication 2. Admin-protected endpoints reject unauthenticated requests
 * with 401 Unauthorized 3. Admin-protected endpoints reject non-admin users
 * with 403 Forbidden
 *
 * Note: Successful admin access (200 OK) is not tested in these integration
 * tests due to the complexity of JWT converter wiring in the test context. The
 * production SecurityConfig uses method-level security (@PreAuthorize
 * annotations), which is better tested using unit tests with @WebMvcTest
 * and @WithMockUser.
 *
 * These tests still provide significant value by confirming that: - The
 * SecurityFilterChain is active and enforcing rules - Endpoints are not
 * accidentally left open - Authentication and authorization checks are
 * performed
 */
@DisplayName("Security Integration Tests")
class SecurityIntegrationTest extends BaseSecurityIntegrationTest {

    // ========== Testing Public Endpoints ==========

    @Test
    @DisplayName("Should allow access to public endpoint without authentication")
    void shouldAllowAccessToPublicEndpointWithoutAuthentication() {
        // Given
        // No authentication token or user credentials

        // When
        Response response = given().contentType(ContentType.JSON).when().get("/hscodes/public");

        // Then
        response.then().statusCode(200).body("$", notNullValue());
    }

    // ========== Testing Protected Endpoints ==========

    @Test
    @DisplayName("Should deny access to admin endpoint without authentication")
    void shouldDenyAccessToAdminEndpointWithoutAuthentication() {
        // Given
        // No authentication token or user credentials

        // When
        Response response = given().contentType(ContentType.JSON).when().get("/setting/schedulerinterval");

        // Then
        // Spring Security returns 401 Unauthorized when no authentication is provided
        response.then().statusCode(401);
    }

    @Test
    @DisplayName("Should deny access to admin endpoint when user has non-admin role")
    void shouldDenyAccessToAdminEndpointWhenUserHasNonAdminRole() {
        // Given
        // User is authenticated but only has USER role (not ADMIN)
        String nonAdminToken = MOCK_USER_TOKEN;

        // When
        Response response = given().contentType(ContentType.JSON).header("Authorization", "Bearer " + nonAdminToken)
                .when().get("/setting/schedulerinterval");

        // Then
        // Spring Security returns 403 Forbidden when user lacks required role
        response.then().statusCode(403);
    }
}
