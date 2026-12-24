package com.app.order.security;

/**
 * The logged-in user, built from the JWT by JwtAuthenticationFilter and stored as the
 * Authentication principal. Inject it into controllers with @AuthenticationPrincipal.
 *
 * @param id    Users.id in auth-service (the token's "userId" claim)
 * @param email the token's subject
 */
public record AuthUser(int id, String email) {
}
