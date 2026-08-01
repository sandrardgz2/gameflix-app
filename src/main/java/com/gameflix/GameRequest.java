package com.gameflix;

/**
 * Body for creating or updating a game. Has no id field, so a client cannot set it.
 */
public record GameRequest(String title, String genre, String description) {

    public boolean isValid() {
        return title != null && !title.isBlank()
                && genre != null && !genre.isBlank();
    }
}
