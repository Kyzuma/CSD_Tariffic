// AWS Cognito Hosted UI Authentication Service
export default {
    // Redirect to Cognito Hosted UI for login
    redirectToLogin() {
        const region = import.meta.env.VITE_COGNITO_REGION || 'us-east-1';
        const userPoolId = import.meta.env.VITE_COGNITO_USER_POOL_ID;
        const clientId = import.meta.env.VITE_COGNITO_APP_CLIENT_ID;
        const redirectUri = encodeURIComponent("https://d84l1y8p4kdic.cloudfront.net");
        console.log(region, userPoolId, clientId, redirectUri);
        console.log("HII")
        const loginUrl = `https://${userPoolId}.auth.${region}.amazoncognito.com/login?` +
            `client_id=${clientId}&` +
            `response_type=code&` +
            `scope=email+openid+phone&` +
            `redirect_uri=${redirectUri}`;
        
        window.location.href = loginUrl;
    },

    // Redirect to Cognito Hosted UI for signup
    redirectToSignup() {
        const region = import.meta.env.VITE_COGNITO_REGION || 'us-east-1';
        const userPoolId = import.meta.env.VITE_COGNITO_USER_POOL_ID;
        const clientId = import.meta.env.VITE_COGNITO_APP_CLIENT_ID;
        const redirectUri = encodeURIComponent("https://d84l1y8p4kdic.cloudfront.net");
        
        const signupUrl = `https://${userPoolId}.auth.${region}.amazoncognito.com/signup?` +
            `client_id=${clientId}&` +
            `response_type=code&` +
            `scope=email+openid+phone&` +
            `redirect_uri=${redirectUri}`;
        
        window.location.href = signupUrl;
    },

    // Handle the callback from Cognito
    handleCallback() {
        const urlParams = new URLSearchParams(window.location.search);
        const code = urlParams.get('code');
        
        if (code) {
            // Exchange code for tokens
            this.exchangeCodeForTokens(code);
        } else {
            console.error('No authorization code received');
            window.location.href = '/';
        }
    },

    // Exchange authorization code for tokens
    exchangeCodeForTokens(code) {
        const region = import.meta.env.VITE_COGNITO_REGION || 'us-east-1';
        const userPoolId = import.meta.env.VITE_COGNITO_USER_POOL_ID;
        const clientId = import.meta.env.VITE_COGNITO_APP_CLIENT_ID;
        const redirectUri = window.location.origin + '/auth/callback';
        
        const tokenUrl = `https://${userPoolId}.auth.${region}.amazoncognito.com/oauth2/token`;
        
        const params = new URLSearchParams();
        params.append('grant_type', 'authorization_code');
        params.append('client_id', clientId);
        params.append('code', code);
        params.append('redirect_uri', redirectUri);
        
        fetch(tokenUrl, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: params
        })
        .then(response => response.json())
        .then(data => {
            if (data.access_token) {
                // Store tokens
                localStorage.setItem('access_token', data.access_token);
                localStorage.setItem('id_token', data.id_token);
                localStorage.setItem('refresh_token', data.refresh_token);
                
                // Get user info and register with backend
                this.registerUserWithBackend(data.id_token);
                
                // Redirect to main app
                window.location.href = '/';
            } else {
                console.error('Token exchange failed:', data);
                window.location.href = '/';
            }
        })
        .catch(error => {
            console.error('Token exchange failed:', error);
            window.location.href = '/';
        });
    },

    // Register user with backend after successful Cognito authentication
    registerUserWithBackend(idToken) {
        try {
            const payload = JSON.parse(atob(idToken.split('.')[1]));
            const userData = {
                cognitoSub: payload.sub,
                email: payload.email,
                name: payload.name || payload.email.split('@')[0]
            };

            // Call backend to register user
            fetch('/auth/register', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${idToken}`
                },
                body: JSON.stringify(userData)
            })
            .then(response => {
                if (!response.ok) {
                    console.warn('Backend registration failed, but user is still authenticated');
                }
            })
            .catch(error => {
                console.warn('Backend registration failed:', error);
            });
        } catch (error) {
            console.error('Error parsing JWT token:', error);
        }
    },

    // Get current user info from JWT token
    getCurrentUser() {
        const idToken = localStorage.getItem('id_token');
        if (idToken) {
            try {
                const payload = JSON.parse(atob(idToken.split('.')[1]));
                return {
                    sub: payload.sub,
                    email: payload.email,
                    name: payload.name || payload.email.split('@')[0]
                };
            } catch (error) {
                console.error('Error parsing JWT:', error);
                return null;
            }
        }
        return null;
    },

    // Check if user is authenticated
    isAuthenticated() {
        const accessToken = localStorage.getItem('access_token');
        if (!accessToken) return false;
        
        // Check if token is expired
        try {
            const payload = JSON.parse(atob(accessToken.split('.')[1]));
            const now = Math.floor(Date.now() / 1000);
            return payload.exp > now;
        } catch (error) {
            return false;
        }
    },

    // Get access token for API calls
    getAccessToken() {
        return localStorage.getItem('access_token');
    },

    // Get ID token for API calls
    getIdToken() {
        return localStorage.getItem('id_token');
    },

    // Logout
    logout() {
        localStorage.removeItem('access_token');
        localStorage.removeItem('id_token');
        localStorage.removeItem('refresh_token');
        
        // Redirect to Cognito logout
        const region = import.meta.env.VITE_COGNITO_REGION || 'us-east-1';
        const userPoolId = import.meta.env.VITE_COGNITO_USER_POOL_ID;
        const clientId = import.meta.env.VITE_COGNITO_APP_CLIENT_ID;
        const logoutUrl = `https://${userPoolId}.auth.${region}.amazoncognito.com/logout?` +
            `client_id=${clientId}&` +
            `logout_uri=${encodeURIComponent(window.location.origin)}`;
        
        window.location.href = logoutUrl;
    }
};
