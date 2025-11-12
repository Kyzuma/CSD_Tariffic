package com.restservice.controller;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminAddUserToGroupRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminCreateUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminCreateUserResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminDisableUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminEnableUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminGetUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminGetUserResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminListGroupsForUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminListGroupsForUserResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminResetUserPasswordRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminUpdateUserAttributesRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CognitoIdentityProviderException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.DeliveryMediumType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.GroupType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserNotFoundException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UsernameExistsException;

@RestController
@RequestMapping("/admin/users")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@Tag(name = "Admin Users", description = "Administrative Cognito user management")
public class AdminUserController {

    private final CognitoIdentityProviderClient cognito;
    private final String userPoolId;

    public AdminUserController(CognitoIdentityProviderClient cognito,
            @Value("${VITE_COGNITO_USER_POOL_ID}") String userPoolId) {
        this.cognito = cognito;
        this.userPoolId = userPoolId;
    }

    /* DTOs */
    public record SimpleMessage(String message) {
    }

    public record UpdateAttrsRequest(Map<String, String> attributes) {
    }

    public record CreateUserRequest(String username, String email, String phoneNumber, String role, // "admin" | "user"
                                                                                                    // | "" — if "", no
                                                                                                    // group
            Map<String, String> attributes // given_name, family_name, etc.
    ) {
    }

    public record ForceChangeRequest(String tempPassword) {
    }

    /* Helpers */
    private Map<String, Object> toUserSummary(UserType u, boolean includeGroups) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("username", u.username());
        m.put("enabled", Boolean.TRUE.equals(u.enabled()));
        m.put("status", u.userStatusAsString());

        Map<String, String> attrs = Optional.ofNullable(u.attributes()).orElseGet(List::of).stream()
                .collect(Collectors.toMap(AttributeType::name, AttributeType::value, (a, b) -> a, LinkedHashMap::new));
        m.put("attributes", attrs);

        if (includeGroups) {
            try {
                AdminListGroupsForUserResponse gr = cognito.adminListGroupsForUser(AdminListGroupsForUserRequest
                        .builder().userPoolId(userPoolId).username(u.username()).limit(60).build());
                List<String> groups = Optional.ofNullable(gr.groups()).orElseGet(List::of).stream()
                        .map(GroupType::groupName).toList();

                m.put("groups", groups);
                m.put("role", groups.stream().findFirst().orElse("user").toLowerCase());
            } catch (CognitoIdentityProviderException ex) {
                m.put("groups", List.of());
                m.put("role", "user");
            }
        }
        return m;
    }

    /* ===== List users ===== */
    @GetMapping
    public ResponseEntity<Object> listUsers(@RequestParam(required = false) String filter,
            @RequestParam(required = false, defaultValue = "50") Integer limit,
            @RequestParam(required = false) String paginationToken,
            @RequestParam(required = false, defaultValue = "true") boolean includeGroups) {
        try {
            ListUsersRequest.Builder req = ListUsersRequest.builder().userPoolId(userPoolId)
                    .limit(Math.min(limit == null ? 50 : limit, 60));

            if (filter != null && !filter.isBlank())
                req.filter(filter);
            if (paginationToken != null && !paginationToken.isBlank())
                req.paginationToken(paginationToken);

            ListUsersResponse resp = cognito.listUsers(req.build());
            List<Map<String, Object>> users = resp.users().stream().map(u -> toUserSummary(u, includeGroups)).toList();

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("users", users);
            out.put("nextToken", resp.paginationToken());
            return ResponseEntity.ok(out);

        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("List users failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    /* ===== Get user ===== */
    @GetMapping("/{username}")
    public ResponseEntity<Object> getUser(@PathVariable String username,
            @RequestParam(required = false, defaultValue = "true") boolean includeGroups) {
        try {
            AdminGetUserResponse resp = cognito
                    .adminGetUser(AdminGetUserRequest.builder().userPoolId(userPoolId).username(username).build());

            Map<String, Object> details = new LinkedHashMap<>();
            details.put("username", resp.username());
            details.put("enabled", Boolean.TRUE.equals(resp.enabled()));
            details.put("status", resp.userStatusAsString());
            details.put("createdAt", resp.userCreateDate() == null ? null : Instant.from(resp.userCreateDate()));
            details.put("lastModified",
                    resp.userLastModifiedDate() == null ? null : Instant.from(resp.userLastModifiedDate()));

            Map<String, String> attrs = Optional.ofNullable(resp.userAttributes()).orElseGet(List::of).stream().collect(
                    Collectors.toMap(AttributeType::name, AttributeType::value, (a, b) -> a, LinkedHashMap::new));
            details.put("attributes", attrs);

            if (includeGroups) {
                try {
                    AdminListGroupsForUserResponse gr = cognito.adminListGroupsForUser(AdminListGroupsForUserRequest
                            .builder().userPoolId(userPoolId).username(username).limit(60).build());
                    List<String> groups = Optional.ofNullable(gr.groups()).orElseGet(List::of).stream()
                            .map(GroupType::groupName).toList();
                    details.put("groups", groups);
                    details.put("role", groups.stream().findFirst().orElse("user").toLowerCase());
                } catch (CognitoIdentityProviderException ex) {
                    details.put("groups", List.of());
                    details.put("role", "user");
                }
            }
            return ResponseEntity.ok(details);

        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new SimpleMessage("User not found: " + username));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Get user failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    /* ===== Update attributes ===== */
    @PutMapping("/{username}/attributes")
    public ResponseEntity<SimpleMessage> updateAttributes(@PathVariable String username,
            @RequestBody UpdateAttrsRequest req) {
        if (req == null || req.attributes() == null || req.attributes().isEmpty()) {
            return ResponseEntity.badRequest().body(new SimpleMessage("No attributes provided"));
        }

        try {
            List<AttributeType> attrs = req.attributes().entrySet().stream()
                    .map(e -> AttributeType.builder().name(e.getKey()).value(e.getValue()).build()).toList();

            cognito.adminUpdateUserAttributes(AdminUpdateUserAttributesRequest.builder().userPoolId(userPoolId)
                    .username(username).userAttributes(attrs).build());

            return ResponseEntity.ok(new SimpleMessage("User attributes updated"));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Update failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    /* ===== Enable / Disable ===== */
    @PostMapping("/{username}/enable")
    public ResponseEntity<SimpleMessage> enable(@PathVariable String username) {
        try {
            cognito.adminEnableUser(AdminEnableUserRequest.builder().userPoolId(userPoolId).username(username).build());
            return ResponseEntity.ok(new SimpleMessage("User enabled"));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Enable failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    @PostMapping("/{username}/disable")
    public ResponseEntity<SimpleMessage> disable(@PathVariable String username) {
        try {
            cognito.adminDisableUser(
                    AdminDisableUserRequest.builder().userPoolId(userPoolId).username(username).build());
            return ResponseEntity.ok(new SimpleMessage("User disabled"));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Disable failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    /* ===== Admin-triggered reset: send code ===== */
    @PostMapping("/{username}/reset-password")
    public ResponseEntity<SimpleMessage> sendResetPasswordMessage(@PathVariable String username) {
        try {
            cognito.adminResetUserPassword(
                    AdminResetUserPasswordRequest.builder().userPoolId(userPoolId).username(username).build());
            return ResponseEntity.ok(new SimpleMessage("Password reset message sent to the user."));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Reset password failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    private ResponseEntity<Object> validateCreateUserRequest(CreateUserRequest req) {
        if (req == null || req.username() == null || req.username().isBlank()) {
            return ResponseEntity.badRequest().body(new SimpleMessage("username is required"));
        }
        if (req.email() == null || req.email().isBlank()) {
            return ResponseEntity.badRequest().body(new SimpleMessage("email is required"));
        }
        return null;
    }

    private List<AttributeType> buildUserAttributes(CreateUserRequest req) {
        List<AttributeType> attrs = new ArrayList<>();
        attrs.add(AttributeType.builder().name("email").value(req.email()).build());
        attrs.add(AttributeType.builder().name("email_verified").value("true").build());

        if (req.phoneNumber() != null && !req.phoneNumber().isBlank()) {
            attrs.add(AttributeType.builder().name("phone_number").value(req.phoneNumber()).build());
        }

        if (req.attributes() != null) {
            req.attributes().forEach((k, v) -> {
                if (v != null && !v.isBlank()) {
                    attrs.add(AttributeType.builder().name(k).value(v).build());
                }
            });
        }

        return attrs;
    }

    private AdminCreateUserResponse createCognitoUser(CreateUserRequest req, List<AttributeType> attrs) {
        AdminCreateUserRequest request = AdminCreateUserRequest.builder().userPoolId(userPoolId)
                .username(req.username()).userAttributes(attrs).desiredDeliveryMediums(DeliveryMediumType.EMAIL)
                .build();

        return cognito.adminCreateUser(request);
    }

    private void assignUserRoleIfNeeded(CreateUserRequest req, AdminCreateUserResponse created) {
        String role = Optional.ofNullable(req.role()).orElse("").trim();
        if (!role.isEmpty() && !"user".equalsIgnoreCase(role)) {
            cognito.adminAddUserToGroup(AdminAddUserToGroupRequest.builder().userPoolId(userPoolId)
                    .username(req.username()).groupName(role).build());
        }
    }

    private Map<String, Object> buildUserSummary(CreateUserRequest req, AdminCreateUserResponse created) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("username", created.user().username());
        summary.put("enabled", Boolean.TRUE.equals(created.user().enabled()));
        summary.put("status", created.user().userStatusAsString());

        Map<String, String> attributes = Optional.ofNullable(created.user().attributes()).orElseGet(List::of).stream()
                .collect(Collectors.toMap(AttributeType::name, AttributeType::value, (a, b) -> a, LinkedHashMap::new));
        summary.put("attributes", attributes);

        appendGroupInfo(req, summary);

        summary.put("emailVerified", true);
        summary.put("invitationSuppressed", false);
        summary.put("deliveryMedium", "EMAIL");
        summary.put("passwordDeliveredBy", "EMAIL");
        summary.put("passwordSet", false);

        return summary;
    }

    private void appendGroupInfo(CreateUserRequest req, Map<String, Object> summary) {
        String role = Optional.ofNullable(req.role()).orElse("user").trim();

        try {
            AdminListGroupsForUserResponse groupsResponse = cognito.adminListGroupsForUser(AdminListGroupsForUserRequest
                    .builder().userPoolId(userPoolId).username(req.username()).limit(60).build());

            List<String> groups = Optional.ofNullable(groupsResponse.groups()).orElseGet(List::of).stream()
                    .map(GroupType::groupName).toList();

            summary.put("groups", groups);
            summary.put("role", groups.stream().findFirst().orElse("user").toLowerCase());

        } catch (CognitoIdentityProviderException ignored) {
            summary.put("groups", List.of(role.isEmpty() ? "user" : role));
            summary.put("role", role.isEmpty() ? "user" : role.toLowerCase());
        }
    }

    /* ===== Create user (Cognito emails temp password) ===== */
    @PostMapping
    public ResponseEntity<Object> createUser(@RequestBody CreateUserRequest req) {
        try {
            ResponseEntity<Object> validationError = validateCreateUserRequest(req);
            if (validationError != null) {
                return validationError;
            }

            List<AttributeType> attrs = buildUserAttributes(req);
            AdminCreateUserResponse created = createCognitoUser(req, attrs);
            assignUserRoleIfNeeded(req, created);

            Map<String, Object> summary = buildUserSummary(req, created);
            return ResponseEntity.status(HttpStatus.CREATED).body(summary);

        } catch (UsernameExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new SimpleMessage("Username already exists: " + (req != null ? req.username() : "<null>")));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Create user failed: " + e.awsErrorDetails().errorMessage()));
        }
    }
}
