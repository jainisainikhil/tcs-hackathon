
package com.tcs.sparepartsplanner.auth;

import com.tcs.sparepartsplanner.user.*;
import com.tcs.sparepartsplanner.security.JwtService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthController(UserRepository users,
                          PasswordEncoder encoder,
                          AuthenticationManager authManager,
                          JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    public record AuthRequest(
        @NotBlank String username,
        @NotBlank String password) {}

    public record AuthResponse(
        String token,
        String tokenType,
        String username) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody AuthRequest request) {

        if (users.existsByUsername(request.username())) {
            return ResponseEntity.status(409)
                    .body("Username already exists");
        }

        AppUser user = new AppUser(
                request.username(),
                encoder.encode(request.password()));

        users.save(user);

        return ResponseEntity.status(201)
                .body("User registered successfully");
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody AuthRequest request) {

        authManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.username(),
                request.password()));

        String token =
                jwtService.generateToken(request.username());

        return new AuthResponse(
                token, "Bearer", request.username());
    }
}

