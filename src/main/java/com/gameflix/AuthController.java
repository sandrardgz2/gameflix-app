package com.gameflix;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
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
    private final JwtService jwtService;

    // Spring injects UserService and JwtService here.
    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    /**
     * POST /register
     * @RequestBody tells Spring to convert the incoming JSON into an AuthRequest.
     */
    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@RequestBody AuthRequest request) {
        return switch (userService.register(request.username(), request.password())) {
            case SUCCESS -> ResponseEntity.ok(
                    new MessageResponse("User registered successfully"));
            // 409 HTTP status for "already exists".
            case USERNAME_TAKEN -> ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new MessageResponse("Username already exists"));
            case INVALID_INPUT -> ResponseEntity.badRequest()
                    .body(new MessageResponse("Username and password are required"));
        };
    }

    /**
     * POST /login
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return userService.authenticate(request.username(), request.password())
                .map(user -> ResponseEntity.ok(new AuthResponse(
                        "Login successful",
                        jwtService.generateToken(user),
                        user.getRole().name())))
                // Same message for "no such user" and "wrong password" so attackers
                // cannot discover valid usernames.
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(AuthResponse.failure("Invalid username or password")));
    }

    /**
     * Returns the current user. JwtAuthenticationFilter has already validated the
     * token by the time this runs, so there is no token handling here.
     */
    @GetMapping("/me")
    public ResponseEntity<MessageResponse> me(@AuthenticationPrincipal String username) {
        return ResponseEntity.ok(new MessageResponse("You are logged in as " + username));
    }
}
