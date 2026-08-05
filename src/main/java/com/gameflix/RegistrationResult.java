package com.gameflix;

/**
 * Outcome of a registration attempt. A boolean could not distinguish a taken
 * username from invalid input, which left both callers guessing.
 */
public enum RegistrationResult {
    SUCCESS,
    USERNAME_TAKEN,
    INVALID_INPUT
}
