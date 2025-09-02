import { CognitoUserPool, CognitoUser, AuthenticationDetails } from 'amazon-cognito-identity-js';

// AWS Cognito Config (Replace with your actual details)
const poolData = {
    UserPoolId: process.env.VUE_APP_COGNITO_USER_POOL_ID, // Your Cognito User Pool ID
    ClientId: process.env.VUE_APP_COGNITO_APP_CLIENT_ID  // Your Cognito App Client ID
};

const userPool = new CognitoUserPool(poolData);

export default {
    signUp(username, password, email, callback) {
        const attributeList = [
            { Name: "email", Value: email }
        ];

        userPool.signUp(username, password, attributeList, null, (err, result) => {
            callback(err, result);
        });
    },

    login(username, password, callback) {
        const authDetails = new AuthenticationDetails({ Username: username, Password: password });
        const cognitoUser = new CognitoUser({ Username: username, Pool: userPool });

        cognitoUser.authenticateUser(authDetails, {
            onSuccess: (result) => {
                localStorage.setItem('user', JSON.stringify(result));
                callback(null, result);
            },
            onFailure: (err) => {
                callback(err, null);
            }
        });
    },

    getSession(callback) {
        const cognitoUser = userPool.getCurrentUser();
        if (cognitoUser) {
            cognitoUser.getSession((err, session) => {
                callback(err, session);
            });
        } else {
            callback(new Error("No active session"), null);
        }
    },

    logout() {
        const cognitoUser = userPool.getCurrentUser();
        if (cognitoUser) {
            cognitoUser.signOut();
        }
        localStorage.removeItem('user');
    }
};
