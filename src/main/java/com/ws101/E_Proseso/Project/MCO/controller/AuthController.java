package com.ws101.E_Proseso.Project.MCO.controller;

import com.ws101.E_Proseso.Project.MCO.config.JwtTokenProvider;
import com.ws101.E_Proseso.Project.MCO.config.SecurityConfig;
import com.ws101.E_Proseso.Project.MCO.dto.*;
import com.ws101.E_Proseso.Project.MCO.model.User;
import com.ws101.E_Proseso.Project.MCO.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * Handles public authentication endpoints.
 * Both paths are permit-all in {@link SecurityConfig} — no JWT is required.
 *
 * <ul>
 *   <li>{@code POST /api/auth/register} → register.html / {@code handleRegister()}</li>
 *   <li>{@code POST /api/auth/login}    → login.html    / {@code handleLogin()}</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider      tokenProvider;

    /**
     * Creates a new RESIDENT account and immediately returns a JWT so the
     * frontend can log the user in without a second round-trip.
     *
     * <p>Returns 409 Conflict if the email is already registered, mirroring
     * the database unique constraint on {@code users.email}.</p>
     *
     * @param req the validated registration payload from register.html
     * @return 201 Created with an {@link AuthResponse}, or 409 Conflict if the email exists
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("An account with this email already exists.");
        }

        User user = User.builder()
                .firstName(req.firstName())
                .lastName(req.lastName())
                .email(req.email())
                .phone(req.phone())
                .password(passwordEncoder.encode(req.password()))
                .build();

        userRepository.save(user);

        // Authenticate immediately to issue a token in the same response.
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        String token = tokenProvider.generateToken(auth);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(buildAuthResponse(user, token));
    }

    /**
     * Validates credentials and issues a signed JWT.
     * Spring Security's {@link AuthenticationManager} handles the password check;
     * a failed attempt throws {@link BadCredentialsException}, which is caught here.
     *
     * <p>{@link DisabledException} is also caught to handle deactivated accounts
     * ({@code user.active == false}) with the same generic error message,
     * avoiding account enumeration.</p>
     *
     * @param req the validated login payload from login.html
     * @return 200 OK with an {@link AuthResponse}, or 401 Unauthorized on failure
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.email(), req.password()));
            User   user  = (User) auth.getPrincipal();
            String token = tokenProvider.generateToken(auth);
            return ResponseEntity.ok(buildAuthResponse(user, token));
        } catch (BadCredentialsException | DisabledException ex) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password.");
        }
    }

    /**
     * Maps a {@link User} entity and a JWT string to the standard {@link AuthResponse} DTO.
     *
     * @param user  the authenticated user entity
     * @param token the signed JWT string
     * @return a populated {@link AuthResponse}
     */
    private AuthResponse buildAuthResponse(User user, String token) {
        return new AuthResponse(
                token,
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
