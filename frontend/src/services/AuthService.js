const AuthService = {
  async handleCallback() {
    const params = new URLSearchParams(window.location.search);
    const redirect = params.get("redirect") || "/";
    window.location.replace(redirect);
  },
};

export default AuthService;
