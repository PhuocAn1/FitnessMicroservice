
export const authConfig = {
  clientId: 'oauth2-pkce-client',
  authorizationEndpoint: 'http://localhost:8181/realms/fitness-oauth2/protocol/openid-connect/auth',
  tokenEndpoint: 'http://localhost:8181/realms/fitness-oauth2/protocol/openid-connect/token',
  redirectUri: 'http://localhost:5173/',
  scope: 'openid profile email offline_access',
  logoutEndPoint: 'http://localhost:8181/realms/fitness-oauth2/protocol/openid-connect/logout',
  onRefreshTokenExpire: (event) => {
    // ✅ triggers login only when refresh fails
    console.log("Refresh token expired. Logging in again.");
    event.logIn(); // optional: show a modal or toast before this
  },
  autoLogin: false, // 👈 prevent automatic login on first load
}