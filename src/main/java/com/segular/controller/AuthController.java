package com.segular.controller;

import com.segular.dto.*;
import com.segular.service.AuthService;
import com.segular.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "API d'authentification")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "Connexion utilisateur", description = "Authentifie un utilisateur et retourne les tokens JWT")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
        System.out.println("🎯 /api/auth/login appelé avec: " + request.getEmail());

        try {
            AuthResponse response = authService.authenticate(request);
            System.out.println("✅ Login réussi pour: " + request.getEmail());
            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            System.out.println("❌ BadCredentialsException: " + e.getMessage());
            return ResponseEntity.status(401).body(Map.of(
                    "error", "Échec de l'authentification",
                    "message", "Nom d'utilisateur ou mot de passe incorrect",
                    "timestamp", java.time.LocalDateTime.now().toString()
            ));

        } catch (UsernameNotFoundException e) {
            System.out.println("❌ UsernameNotFoundException: " + e.getMessage());
            return ResponseEntity.status(401).body(Map.of(
                    "error", "Utilisateur non trouvé",
                    "message", "Aucun compte trouvé avec ce nom d'utilisateur",
                    "timestamp", java.time.LocalDateTime.now().toString()
            ));

        } catch (Exception e) {
            System.out.println("❌ Erreur login: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(401).body(Map.of(
                    "error", "Erreur d'authentification",
                    "message", e.getMessage(),
                    "timestamp", java.time.LocalDateTime.now().toString()
            ));
        }
    }

    @PostMapping("/register")
    @Operation(summary = "Inscription utilisateur", description = "Crée un nouveau compte utilisateur sans authentification")
    public ResponseEntity<?> register(@Valid @RequestBody CreateUserRequest request) {
        try {
            System.out.println("🎯 /api/auth/register appelé avec: " + request.getUsername());
            UserDto createdUser = userService.createUser(request);
            System.out.println("✅ Utilisateur créé: " + createdUser.getUsername());
            return ResponseEntity.ok(createdUser);

        } catch (RuntimeException e) {
            System.out.println("❌ Erreur inscription: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Erreur lors de l'inscription",
                    "message", e.getMessage(),
                    "timestamp", java.time.LocalDateTime.now().toString()
            ));
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rafraîchir le token", description = "Génère un nouveau access token à partir d'un refresh token valide")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            AuthResponse response = authService.refreshToken(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of(
                    "error", "Token invalide",
                    "message", e.getMessage(),
                    "timestamp", java.time.LocalDateTime.now().toString()
            ));
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "Déconnexion", description = "Déconnecte l'utilisateur et invalide le refresh token")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authorizationHeader) {
        try {
            String token = authorizationHeader.substring(7); // Remove "Bearer " prefix
            String username = authService.getUsernameFromToken(token);
            authService.logout(username);
            return ResponseEntity.ok(Map.of(
                    "message", "Déconnexion réussie",
                    "timestamp", java.time.LocalDateTime.now().toString()
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Erreur lors de la déconnexion",
                    "message", e.getMessage()
            ));
        }
    }
}