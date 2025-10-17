package com.restservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')") // require group "Admin" -> ROLE_ADMIN (via your converter)
public class AdminUserController {

    private final CognitoIdentityProviderClient cognito;
    private final String userPoolId;

    public AdminUserController(CognitoIdentityProviderClient cognito,
            @Value("${VITE_COGNITO_USER_POOL_ID}") String userPoolId) {
        this.cognito = cognito;
        this.userPoolId = userPoolId;
    }

    // Simple message DTO for uniform responses
    public record SimpleMessage(String message) {
    }

    // Map AWS SDK's UserType -> plain Map for JSON
    private Map<String, Object> toUserSummary(UserType u) {
        Map<String, String> attrs = (u.attributes() == null)
                ? Map.of()
                : u.attributes().stream()
                        .collect(Collectors.toMap(AttributeType::name, AttributeType::value, (a, b) -> b));

        Map<String, Object> m = new HashMap<>();
        m.put("username", u.username());
        m.put("enabled", u.enabled());
        m.put("status", u.userStatusAsString());
        m.put("attributes", attrs);
        return m;
    }

    // 1) List users (optionally with Cognito filter)
    @GetMapping
    public ResponseEntity<?> listUsers(@RequestParam(required = false) String filter,
            @RequestParam(required = false, defaultValue = "50") Integer limit,
            @RequestParam(required = false) String paginationToken) {
        try {
            ListUsersRequest.Builder req = ListUsersRequest.builder().userPoolId(userPoolId).limit(Math.min(limit, 60)); // Cognito
                                                                                                                            // max
                                                                                                                            // 60

            if (filter != null && !filter.isBlank())
                req.filter(filter);
            if (paginationToken != null && !paginationToken.isBlank())
                req.paginationToken(paginationToken);

            ListUsersResponse resp = cognito.listUsers(req.build());

            List<Map<String, Object>> users = resp.users().stream().map(this::toUserSummary)
                    .collect(Collectors.toList());

            Map<String, Object> out = new HashMap<>();
            out.put("users", users);
            out.put("nextToken", resp.paginationToken());
            return ResponseEntity.ok(out);

        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("List users failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    // 2) Get a single user by username
    @GetMapping("/{username}")
    public ResponseEntity<?> getUser(@PathVariable String username) {
        try {
            AdminGetUserResponse resp = cognito
                    .adminGetUser(AdminGetUserRequest.builder().userPoolId(userPoolId).username(username).build());

            Map<String, Object> details = new HashMap<>();
            details.put("username", resp.username());
            details.put("enabled", resp.enabled());
            details.put("status", resp.userStatusAsString());
            details.put("createdAt", resp.userCreateDate());
            details.put("lastModified", resp.userLastModifiedDate());
            details.put("attributes", resp.userAttributes().stream()
                    .collect(Collectors.toMap(AttributeType::name, AttributeType::value, (a, b) -> b)));

            return ResponseEntity.ok(details);

        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new SimpleMessage("User not found: " + username));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Get user failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    // 3) Update user attributes
    public record UpdateAttrsRequest(Map<String, String> attributes) {
    }

    @PutMapping("/{username}/attributes")
    public ResponseEntity<?> updateAttributes(@PathVariable String username, @RequestBody UpdateAttrsRequest req) {
        if (req == null || req.attributes() == null || req.attributes().isEmpty()) {
            return ResponseEntity.badRequest().body(new SimpleMessage("No attributes provided"));
        }

        try {
            List<AttributeType> attrs = req.attributes().entrySet().stream()
                    .map(e -> AttributeType.builder().name(e.getKey()).value(e.getValue()).build())
                    .collect(Collectors.toList());

            cognito.adminUpdateUserAttributes(AdminUpdateUserAttributesRequest.builder().userPoolId(userPoolId)
                    .username(username).userAttributes(attrs).build());

            return ResponseEntity.ok(new SimpleMessage("User attributes updated"));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Update failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    // 4) Enable / Disable user
    @PostMapping("/{username}/enable")
    public ResponseEntity<?> enable(@PathVariable String username) {
        try {
            cognito.adminEnableUser(AdminEnableUserRequest.builder().userPoolId(userPoolId).username(username).build());
            return ResponseEntity.ok(new SimpleMessage("User enabled"));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Enable failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    @PostMapping("/{username}/disable")
    public ResponseEntity<?> disable(@PathVariable String username) {
        try {
            cognito.adminDisableUser(
                    AdminDisableUserRequest.builder().userPoolId(userPoolId).username(username).build());
            return ResponseEntity.ok(new SimpleMessage("User disabled"));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Disable failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    // 5) Set / reset user password
    public record SetPasswordRequest(String password, boolean permanent) {
    }

    @PostMapping("/{username}/set-password")
    public ResponseEntity<?> setPassword(@PathVariable String username, @RequestBody SetPasswordRequest req) {
        try {
            cognito.adminSetUserPassword(AdminSetUserPasswordRequest.builder().userPoolId(userPoolId).username(username)
                    .password(req.password()).permanent(req.permanent()).build());
            return ResponseEntity.ok(new SimpleMessage("Password updated"));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Set password failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    // 6) Delete user
    @DeleteMapping("/{username}")
    public ResponseEntity<?> deleteUser(@PathVariable String username) {
        try {
            cognito.adminDeleteUser(AdminDeleteUserRequest.builder().userPoolId(userPoolId).username(username).build());
            return ResponseEntity.ok(new SimpleMessage("User deleted"));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Delete failed: " + e.awsErrorDetails().errorMessage()));
        }
    }
}
