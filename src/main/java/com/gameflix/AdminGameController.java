package com.gameflix;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Game management. No role checks are needed here because SecurityConfig
 * restricts every /admin/** path to the ADMIN role.
 */
@RestController
@RequestMapping("/admin/games")
public class AdminGameController {

    private final GameService gameService;

    public AdminGameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody GameRequest request) {
        if (!request.isValid()) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Title and genre are required"));
        }
        Game created = gameService.create(request.title(), request.genre(), request.description());
        return ResponseEntity.status(201).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody GameRequest request) {
        if (!request.isValid()) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Title and genre are required"));
        }
        return gameService.update(id, request.title(), request.genre(), request.description())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(new MessageResponse("Game not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        if (!gameService.delete(id)) {
            return ResponseEntity.status(404).body(new MessageResponse("Game not found"));
        }
        return ResponseEntity.ok(new MessageResponse("Game deleted successfully"));
    }
}
