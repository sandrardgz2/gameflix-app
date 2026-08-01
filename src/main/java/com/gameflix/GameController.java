package com.gameflix;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-only catalog endpoints. Requires a valid token, but any role.
 */
@RestController
@RequestMapping("/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    /**
     * GET /games, /games?search=halo or /games?genre=Shooter
     */
    @GetMapping
    public List<Game> list(@RequestParam(required = false) String search,
                           @RequestParam(required = false) String genre) {
        return gameService.findAll(search, genre);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Game> getOne(@PathVariable Long id) {
        return gameService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
