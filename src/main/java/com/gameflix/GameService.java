package com.gameflix;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

/**
 * Business logic for the game catalog. Access rules live in SecurityConfig.
 */
@Service
public class GameService {

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    /**
     * All games, optionally filtered by a title search or a genre.
     */
    public List<Game> findAll(String search, String genre) {
        if (search != null && !search.isBlank()) {
            return gameRepository.findByTitleContainingIgnoreCase(search.trim());
        }
        if (genre != null && !genre.isBlank()) {
            return gameRepository.findByGenreIgnoreCase(genre.trim());
        }
        return gameRepository.findAll();
    }

    public Optional<Game> findById(Long id) {
        return gameRepository.findById(id);
    }

    public Game create(String title, String genre, String description) {
        return gameRepository.save(new Game(title, genre, description));
    }

    /**
     * Loads the game first so an unknown id returns empty instead of inserting a new row.
     * @return the updated game, or empty if no game has that id.
     */
    public Optional<Game> update(Long id, String title, String genre, String description) {
        return gameRepository.findById(id).map(game -> {
            game.setTitle(title);
            game.setGenre(genre);
            game.setDescription(description);
            return gameRepository.save(game);
        });
    }

    /**
     * @return true if a game was deleted, false if the id did not exist.
     */
    public boolean delete(Long id) {
        if (!gameRepository.existsById(id)) {
            return false;
        }
        gameRepository.deleteById(id);
        return true;
    }
}
