package com.gameflix;

/**
 * Data holder — converts JSON into a Java object
 */
public record AuthRequest(String username, String password) {
}
