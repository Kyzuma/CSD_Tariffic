package com.restservice.controller;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthFlowType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ChallengeNameType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CodeMismatchException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CognitoIdentityProviderException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ConfirmForgotPasswordRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ConfirmSignUpRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ExpiredCodeException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ForgotPasswordRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.GlobalSignOutRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InvalidParameterException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InvalidPasswordException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.LimitExceededException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.NotAuthorizedException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.PasswordResetRequiredException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.RespondToAuthChallengeRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.RespondToAuthChallengeResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.SignUpRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.SignUpResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UpdateUserAttributesRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserNotFoundException;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication and profile management endpoints")
public class AuthController {

    private final CognitoIdentityProviderClient cognito;
    private final String clientId;
    private final String clientSecret;

    private static final String COOKIE_ACCESS = "ACCESS_TOKEN";
    private static final String COOKIE_ID = "ID_TOKEN";
    private static final String COOKIE_REFRESH = "REFRESH_TOKEN";
    private static final String COOKIE_USERNAME = "USERNAME";

    public AuthController(CognitoIdentityProviderClient cognito,
            @Value("${VITE_COGNITO_APP_CLIENT_ID}") String clientId,
            @Value("${VITE_COGNITO_APP_CLIENT_SECRET:}") String clientSecret) {
        this.cognito = cognito;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    @Autowired
    private JwtDecoder jwtDecoder;

    // === DTOs ===
    public record LoginRequest(String username, String password) {
    }

    public record ChallengeRequest(String session, String code, String username) {
    }

    public record RefreshRequest(String refreshToken) {
    }

    public record TokenBundle(String idToken, String accessToken, String refreshToken, Integer expiresIn,
            String tokenType) {
    }

    public record ChallengeNeeded(String challengeName, String session) {
    }

    public record SimpleMessage(String message) {
    }

    public record NewPasswordRequest(String username, String newPassword, String session,
            Map<String, String> attributes) {
    }

    public record RegisterRequest(String username, String password, String email, // not optional
            String phoneNumber, Map<String, String> attributes) {
    }

    public record ConfirmRequest(String username, String code) {
    }

    public record ProfileUpdateRequest(String givenName, String familyName) {
    }

    public record ForgotRequest(String username) {
    }

    public record ConfirmForgotRequest(String username, String code, String newPassword) {
    }

    public record ChangePasswordBody(String currentPassword, String newPassword) {
    }

    // === Helpers ===
    private void setCookie(HttpServletRequest req, HttpServletResponse res, String name, String value,
            int maxAgeSeconds, boolean httpOnly) {
        Cookie c = new Cookie(name, value);
        c.setPath("/");
        c.setSecure(req.isSecure());
        c.setHttpOnly(httpOnly);
        c.setMaxAge(maxAgeSeconds);
        res.addCookie(c);
    }

    private void clearCookie(HttpServletResponse res, String name) {
        Cookie c = new Cookie(name, "");
        c.setPath("/");
        c.setMaxAge(0);
        res.addCookie(c);
    }

    private static TokenBundle toBundle(AuthenticationResultType ar) {
        return new TokenBundle(ar.idToken(), ar.accessToken(), ar.refreshToken(), ar.expiresIn(), ar.tokenType());
    }

    // Compute SECRET_HASH required by Cognito when client has a secret
    private String secretHash(String username) {
        if (clientSecret == null || clientSecret.isBlank())
            return null;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(clientSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal((username + clientId).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to compute SECRET_HASH", e);
        }
    }

    // ===== Endpoints =====

    @PostMapping("/login")
    @Operation(summary = "Authenticate a user with Cognito user/password")
    public ResponseEntity<Object> login(@RequestBody LoginRequest reqBody, HttpServletRequest req,
            HttpServletResponse res) {
        try {
            Map<String, String> authParams = new HashMap<>();
            authParams.put("USERNAME", reqBody.username());
            authParams.put("PASSWORD", reqBody.password());
            String sh = secretHash(reqBody.username());
            if (sh != null)
                authParams.put("SECRET_HASH", sh);

            InitiateAuthResponse resp = cognito.initiateAuth(InitiateAuthRequest.builder()
                    .authFlow(AuthFlowType.USER_PASSWORD_AUTH).clientId(clientId).authParameters(authParams).build());

            ChallengeNameType challenge = resp.challengeName();
            if (challenge != null && challenge != ChallengeNameType.UNKNOWN_TO_SDK_VERSION) {
                // store username in a cookie so MFA step can reuse it if needed
                setCookie(req, res, COOKIE_USERNAME, reqBody.username(), (int) Duration.ofMinutes(15).toSeconds(),
                        true);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ChallengeNeeded(challenge.toString(), resp.session()));
            }

            AuthenticationResultType ar = resp.authenticationResult();

            setCookie(req, res, COOKIE_ACCESS, ar.accessToken(), ar.expiresIn(), true);

            String rtLogin = ar.refreshToken();
            if (rtLogin != null && !rtLogin.isEmpty()) {
                setCookie(req, res, COOKIE_REFRESH, rtLogin, (int) Duration.ofDays(14).toSeconds(), true);
            }

            setCookie(req, res, COOKIE_ID, ar.idToken(), ar.expiresIn(), true);
            // keep username for refresh SECRET_HASH
            setCookie(req, res, COOKIE_USERNAME, reqBody.username(), (int) Duration.ofDays(14).toSeconds(), true);

            return ResponseEntity.ok(toBundle(ar));

        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new SimpleMessage("Login failed: " + e.awsErrorDetails().errorMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new SimpleMessage("Login error: " + e.getMessage()));
        }
    }

    @PostMapping("/challenge/mfa")
    @Operation(summary = "Complete the MFA challenge for pending logins")
    public ResponseEntity<Object> mfa(@RequestBody ChallengeRequest reqBody, HttpServletRequest req,
            HttpServletResponse res) {
        try {
            Map<String, String> challengeResponses = new HashMap<>();
            challengeResponses.put("USERNAME", reqBody.username());
            challengeResponses.put("SOFTWARE_TOKEN_MFA_CODE", reqBody.code()); // or SMS_MFA_CODE
            String sh = secretHash(reqBody.username());
            if (sh != null)
                challengeResponses.put("SECRET_HASH", sh);

            RespondToAuthChallengeResponse ch = cognito.respondToAuthChallenge(RespondToAuthChallengeRequest.builder()
                    .challengeName(ChallengeNameType.SOFTWARE_TOKEN_MFA) // or SMS_MFA
                    .clientId(clientId).session(reqBody.session()).challengeResponses(challengeResponses).build());

            AuthenticationResultType ar = ch.authenticationResult();

            setCookie(req, res, COOKIE_ACCESS, ar.accessToken(), ar.expiresIn(), true);

            String rtMfa = ar.refreshToken();
            if (rtMfa != null && !rtMfa.isEmpty()) {
                setCookie(req, res, COOKIE_REFRESH, rtMfa, (int) Duration.ofDays(14).toSeconds(), true);
            }

            setCookie(req, res, COOKIE_ID, ar.idToken(), ar.expiresIn(), true);
            // keep/refresh username cookie
            setCookie(req, res, COOKIE_USERNAME, reqBody.username(), (int) Duration.ofDays(14).toSeconds(), true);

            return ResponseEntity.ok(toBundle(ar));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new SimpleMessage("MFA failed: " + e.awsErrorDetails().errorMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new SimpleMessage("MFA error: " + e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh an access token using a refresh token")
    public ResponseEntity<Object> refresh(
            @CookieValue(name = COOKIE_REFRESH, required = false) String refreshFromCookie,
            @CookieValue(name = COOKIE_USERNAME, required = false) String usernameFromCookie,
            @RequestBody(required = false) RefreshRequest body, HttpServletRequest req, HttpServletResponse res) {
        String refreshToken = refreshFromCookie != null
                ? refreshFromCookie
                : (body != null ? body.refreshToken() : null);

        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new SimpleMessage("Missing refresh token"));
        }

        try {
            Map<String, String> params = new HashMap<>();
            params.put("REFRESH_TOKEN", refreshToken);

            // When client has a secret, Cognito requires USERNAME + SECRET_HASH on refresh
            // too
            String username = usernameFromCookie; // could also be added to body if preferred
            if (clientSecret != null && !clientSecret.isBlank()) {
                if (username == null || username.isBlank()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                            new SimpleMessage("Missing username for SECRET_HASH (set COOKIE 'USERNAME' at login)"));
                }
                params.put("USERNAME", username);
                String sh = secretHash(username);
                params.put("SECRET_HASH", sh);
            }

            InitiateAuthResponse refreshed = cognito.initiateAuth(InitiateAuthRequest.builder()
                    .authFlow(AuthFlowType.REFRESH_TOKEN_AUTH).clientId(clientId).authParameters(params).build());

            AuthenticationResultType ar = refreshed.authenticationResult();

            setCookie(req, res, COOKIE_ACCESS, ar.accessToken(), ar.expiresIn(), true);

            String rtRef = ar.refreshToken();
            if (rtRef != null && !rtRef.isEmpty()) {
                setCookie(req, res, COOKIE_REFRESH, rtRef, (int) Duration.ofDays(14).toSeconds(), true);
            }

            setCookie(req, res, COOKIE_ID, ar.idToken(), ar.expiresIn(), true);

            return ResponseEntity.ok(toBundle(ar));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new SimpleMessage("Refresh failed: " + e.awsErrorDetails().errorMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new SimpleMessage("Refresh error: " + e.getMessage()));
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "Log the user out and clear Cognito cookies")
    public ResponseEntity<Void> logout(HttpServletRequest req, HttpServletResponse res,
            @CookieValue(name = COOKIE_ACCESS, required = false) String accessToken) {
        try {
            if (accessToken != null && !accessToken.isBlank()) {
                try {
                    cognito.globalSignOut(GlobalSignOutRequest.builder().accessToken(accessToken).build());
                } catch (Exception e) {
                    e.printStackTrace(); // keep going
                }
            }
            clearCookie(res, COOKIE_ACCESS);
            clearCookie(res, COOKIE_REFRESH);
            clearCookie(res, COOKIE_ID);
            clearCookie(res, COOKIE_USERNAME);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            e.printStackTrace();
            try {
                clearCookie(res, COOKIE_ACCESS);
                clearCookie(res, COOKIE_REFRESH);
                clearCookie(res, COOKIE_ID);
                clearCookie(res, COOKIE_USERNAME);
            } catch (Exception ignored) {
            }
            return ResponseEntity.noContent().build();
        }
    }

    @GetMapping("/me")
    @Operation(summary = "Return decoded details for the current user")
    public ResponseEntity<Object> me(HttpServletRequest request) {
        // Manually extract ID token from cookie
        String idToken = extractIdTokenFromCookie(request);

        if (idToken == null) {
            return ResponseEntity.status(401).body(new SimpleMessage("No ID token"));
        }

        try {
            // Decode and validate ID token
            Jwt jwt = jwtDecoder.decode(idToken);
            Map<String, Object> claims = jwt.getClaims();

            // Remove sensitive/unnecessary claims
            Map<String, Object> filteredClaims = claims.entrySet().stream()
                    .filter(entry -> !entry.getKey().equals("aud")).filter(entry -> !entry.getKey().equals("iss"))
                    .filter(entry -> !entry.getKey().equals("token_use"))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            return ResponseEntity.ok(filteredClaims);
        } catch (JwtException e) {
            return ResponseEntity.status(401).body(new SimpleMessage("Invalid token"));
        }
    }

    private String extractIdTokenFromCookie(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("ID_TOKEN".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    // Handle the NEW_PASSWORD_REQUIRED challenge
    @PostMapping("/challenge/new-password")
    @Operation(summary = "Complete the new password required challenge")
    public ResponseEntity<Object> newPassword(@RequestBody NewPasswordRequest req, HttpServletRequest httpReq,
            HttpServletResponse res) {
        try {
            Map<String, String> responses = new HashMap<>();
            responses.put("USERNAME", req.username());
            responses.put("NEW_PASSWORD", req.newPassword());

            // If your client has a secret, include SECRET_HASH
            String sh = secretHash(req.username());
            if (sh != null)
                responses.put("SECRET_HASH", sh);

            // If Cognito asked for additional user attributes, include them as
            // userAttributes.<attr>
            if (req.attributes() != null) {
                req.attributes().forEach((k, v) -> responses.put("userAttributes." + k, v));
            }

            RespondToAuthChallengeResponse ch = cognito.respondToAuthChallenge(
                    RespondToAuthChallengeRequest.builder().challengeName(ChallengeNameType.NEW_PASSWORD_REQUIRED)
                            .clientId(clientId).session(req.session()).challengeResponses(responses).build());

            AuthenticationResultType ar = ch.authenticationResult();

            // Same cookie handling as your login
            setCookie(httpReq, res, COOKIE_ACCESS, ar.accessToken(), ar.expiresIn(), true);
            if (ar.refreshToken() != null && !ar.refreshToken().isEmpty()) {
                setCookie(httpReq, res, COOKIE_REFRESH, ar.refreshToken(), (int) Duration.ofDays(14).toSeconds(), true);
            }
            setCookie(httpReq, res, COOKIE_ID, ar.idToken(), ar.expiresIn(), true);
            setCookie(httpReq, res, COOKIE_USERNAME, req.username(), (int) Duration.ofDays(14).toSeconds(), true);

            return ResponseEntity.ok(toBundle(ar));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new SimpleMessage("NEW_PASSWORD_REQUIRED failed: " + e.awsErrorDetails().errorMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new SimpleMessage("NEW_PASSWORD_REQUIRED error: " + e.getMessage()));
        }
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new Cognito user")
    public ResponseEntity<Object> register(@RequestBody RegisterRequest req) {
        try {
            // Build user attributes
            java.util.List<AttributeType> attrs = new java.util.ArrayList<>();
            if (req.email() != null && !req.email().isBlank()) {
                attrs.add(AttributeType.builder().name("email").value(req.email()).build());
            }
            if (req.phoneNumber() != null && !req.phoneNumber().isBlank()) {
                // Must be in E.164 format if your pool verifies phone numbers
                attrs.add(AttributeType.builder().name("phone_number").value(req.phoneNumber()).build());
            }
            if (req.attributes() != null) {
                req.attributes().forEach((k, v) -> {
                    if (v != null) {
                        attrs.add(AttributeType.builder().name(k).value(v).build());
                    } else {
                        attrs.add(AttributeType.builder().name(k).value("").build());
                    }
                });
            }

            SignUpRequest.Builder b = SignUpRequest.builder().clientId(clientId).username(req.username())
                    .password(req.password()).userAttributes(attrs);

            String sh = secretHash(req.username());
            if (sh != null)
                b = b.secretHash(sh);

            SignUpResponse resp = cognito.signUp(b.build());

            // Cognito typically requires confirmation unless the pool auto-confirms.
            boolean confirmed = resp.userConfirmed();
            String destination = resp.codeDeliveryDetails() != null ? resp.codeDeliveryDetails().destination() : null;

            Map<String, Object> payload = new HashMap<>();
            payload.put("userConfirmed", confirmed);
            payload.put("message",
                    confirmed
                            ? "Registration complete."
                            : "Registration created. Check your email/SMS for the verification code.");
            if (destination != null)
                payload.put("codeSentTo", destination);

            return ResponseEntity.status(confirmed ? HttpStatus.CREATED : HttpStatus.ACCEPTED).body(payload);

        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Register failed: " + e.awsErrorDetails().errorMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new SimpleMessage("Register error: " + e.getMessage()));
        }
    }

    @PostMapping("/confirm")
    @Operation(summary = "Confirm a user's registration with a verification code")
    public ResponseEntity<SimpleMessage> confirm(@RequestBody ConfirmRequest req) {
        try {
            ConfirmSignUpRequest.Builder b = ConfirmSignUpRequest.builder().clientId(clientId).username(req.username())
                    .confirmationCode(req.code());

            String sh = secretHash(req.username());
            if (sh != null)
                b = b.secretHash(sh);

            cognito.confirmSignUp(b.build());
            return ResponseEntity.ok(new SimpleMessage("Account confirmed. You can now log in."));

        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Confirm failed: " + e.awsErrorDetails().errorMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new SimpleMessage("Confirm error: " + e.getMessage()));
        }
    }

    // === NEW: Forgot password (send code) ===
    @PostMapping("/forgot")
    @Operation(summary = "Initiate the forgot password flow")
    public ResponseEntity<SimpleMessage> forgot(@RequestBody ForgotRequest body) {
        if (body == null || body.username() == null || body.username().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new SimpleMessage("username is required"));
        }

        try {
            ForgotPasswordRequest.Builder req = ForgotPasswordRequest.builder().clientId(clientId)
                    .username(body.username());

            String sh = secretHash(body.username());
            if (sh != null)
                req = req.secretHash(sh);

            cognito.forgotPassword(req.build());
            // Avoid user enumeration — always return success
            return ResponseEntity.ok(new SimpleMessage("Reset code sent."));
        } catch (UserNotFoundException e) {
            return ResponseEntity.ok(new SimpleMessage("Reset code sent."));
        } catch (InvalidParameterException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Invalid request: " + e.awsErrorDetails().errorMessage()));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Forgot password failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    // === NEW: Forgot password confirm (submit code + new password) ===
    @PostMapping("/forgot/confirm")
    @Operation(summary = "Confirm a password reset with the verification code")
    public ResponseEntity<SimpleMessage> confirmForgot(@RequestBody ConfirmForgotRequest body) {
        if (body == null || body.username() == null || body.username().isBlank() || body.code() == null
                || body.code().isBlank() || body.newPassword() == null || body.newPassword().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("username, code and newPassword are required"));
        }

        try {
            ConfirmForgotPasswordRequest.Builder req = ConfirmForgotPasswordRequest.builder().clientId(clientId)
                    .username(body.username()).confirmationCode(body.code()).password(body.newPassword());

            String sh = secretHash(body.username());
            if (sh != null)
                req = req.secretHash(sh);

            cognito.confirmForgotPassword(req.build());
            return ResponseEntity.ok(new SimpleMessage("Password has been reset."));
        } catch (ExpiredCodeException | CodeMismatchException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new SimpleMessage("Invalid or expired code."));
        } catch (InvalidPasswordException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Password does not meet policy: " + e.awsErrorDetails().errorMessage()));
        } catch (UserNotFoundException e) {
            // Avoid enumerating users: reply with same generic error.
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new SimpleMessage("Invalid or expired code."));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Confirm reset failed: " + e.awsErrorDetails().errorMessage()));
        }
    }

    @PutMapping("/profile")
    @Operation(summary = "Update the current user's profile attributes")
    public ResponseEntity<Object> updateProfile(@CookieValue(name = COOKIE_ACCESS, required = false) String accessToken,
            @RequestBody ProfileUpdateRequest req) {
        if (accessToken == null || accessToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new SimpleMessage("Missing access token"));
        }

        java.util.List<AttributeType> attrs = new java.util.ArrayList<>();
        if (req != null) {
            if (req.givenName() != null) {
                attrs.add(AttributeType.builder().name("given_name").value(req.givenName()).build());
            }
            if (req.familyName() != null) {
                attrs.add(AttributeType.builder().name("family_name").value(req.familyName()).build());
            }
        }
        if (attrs.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Nothing to update. Provide givenName and/or familyName."));
        }

        try {
            cognito.updateUserAttributes(
                    UpdateUserAttributesRequest.builder().accessToken(accessToken).userAttributes(attrs).build());

            // 200 OK or 204 No Content both fine; here we echo what changed.
            Map<String, Object> resp = new HashMap<>();
            resp.put("message", "Profile updated.");
            if (req.givenName() != null)
                resp.put("given_name", req.givenName());
            if (req.familyName() != null)
                resp.put("family_name", req.familyName());
            return ResponseEntity.ok(resp);

        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Profile update failed: " + e.awsErrorDetails().errorMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new SimpleMessage("Profile update error: " + e.getMessage()));
        }
    }

    @PutMapping("/password")
    @Operation(summary = "Change the current user's password")
    public ResponseEntity<SimpleMessage> changePassword(
            @CookieValue(name = COOKIE_ACCESS, required = false) String accessToken,
            @RequestBody ChangePasswordBody body) {

        if (accessToken == null || accessToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new SimpleMessage("Missing access token"));
        }
        if (body == null || body.currentPassword() == null || body.currentPassword().isBlank()
                || body.newPassword() == null || body.newPassword().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("currentPassword and newPassword are required"));
        }

        try {
            cognito.changePassword(software.amazon.awssdk.services.cognitoidentityprovider.model.ChangePasswordRequest
                    .builder().accessToken(accessToken).previousPassword(body.currentPassword())
                    .proposedPassword(body.newPassword()).build());

            return ResponseEntity.ok(new SimpleMessage("Password changed."));
        } catch (NotAuthorizedException e) {
            // wrong current password or token invalid
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new SimpleMessage("Current password is incorrect or session is invalid."));
        } catch (InvalidPasswordException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new SimpleMessage("New password does not meet policy: " + e.awsErrorDetails().errorMessage()));
        } catch (PasswordResetRequiredException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Password reset is required; use the forgot-password flow."));
        } catch (LimitExceededException e) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new SimpleMessage("Too many attempts. Please try again later."));
        } catch (CognitoIdentityProviderException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SimpleMessage("Change password failed: " + e.awsErrorDetails().errorMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new SimpleMessage("Change password error: " + e.getMessage()));
        }
    }
}
