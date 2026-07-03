package com.gameflix;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 *Exposes REST APIs
 *
 * @RestController converts returned Java objects into JSON
 */
@RestController
public class AuthController {

    private final UserService userService;

    // Spring injects UserService here.
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * POST /register
     * @RequestBody tells Spring to convert the incoming JSON into an AuthRequest.
     */
    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@RequestBody AuthRequest request) {
        boolean created = userService.register(request.username(), request.password());

        if (!created) {
            // 409 HTTP status for "already exists".
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new MessageResponse("Username already exists"));
        }
        return ResponseEntity.ok(new MessageResponse("User registered successfully"));
    }

    /**
     * POST /login
     */
    @PostMapping("/login")
    public ResponseEntity<MessageResponse> login(@RequestBody AuthRequest request) {
        boolean success = userService.login(request.username(), request.password());

        if (!success) {
            // 401 UNAUTHORIZED = bad credentials.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Invalid username or password"));
        }
        return ResponseEntity.ok(new MessageResponse("Login successful"));
    }
}
