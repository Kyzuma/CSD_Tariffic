package com.restservice.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthFlowType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthResponse;

@Service
public class CognitoAuthService {

    private final CognitoIdentityProviderClient cognito;

    @Value("${VITE_COGNITO_APP_CLIENT_ID}")
    String clientId;

    public CognitoAuthService(CognitoIdentityProviderClient cognito) {
        this.cognito = cognito;
    }

    public AuthenticationResultType login(String username, String password) {
        Map<String, String> authParams = Map.of("USERNAME", username, "PASSWORD", password);

        InitiateAuthResponse resp = cognito.initiateAuth(
                b -> b.authFlow(AuthFlowType.USER_PASSWORD_AUTH).clientId(clientId).authParameters(authParams));

        if (resp.challengeName() != null && !resp.challengeName().toString().isEmpty()) {
            throw new IllegalStateException("Challenge: " + resp.challengeNameAsString());
        }

        return resp.authenticationResult();
    }
}
