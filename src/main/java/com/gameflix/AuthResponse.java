package com.gameflix;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Login response. NON_NULL omits the token and role on a failed login.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthResponse(String message, String token, String role) {

    public static AuthResponse failure(String message) {
        return new AuthResponse(message, null, null);
    }
}
