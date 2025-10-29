package com.segular.controller;

import com.segular.dto.CreateUserRequest;
import com.segular.dto.UpdateUserRequest;
import com.segular.dto.UserDto;
import com.segular.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@Tag(name = "Admin - Users", description = "API d'administration des utilisateurs (ADMIN seulement)")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Créer un utilisateur",
            description = "Crée un nouvel utilisateur - Réservé aux administrateurs"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur créé avec succès",
                    content = @Content(schema = @Schema(implementation = UserDto.class))),
            @ApiResponse(responseCode = "400", description = "Erreur de validation ou utilisateur existe déjà"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Non autorisé (rôle ADMIN requis)")
    })
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            UserDto createdUser = userService.createUser(request);
            return ResponseEntity.ok(createdUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Erreur lors de la création de l'utilisateur",
                    "message", e.getMessage(),
                    "timestamp", java.time.LocalDateTime.now().toString()
            ));
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Lister tous les utilisateurs",
            description = "Récupère la liste de tous les utilisateurs - Réservé aux administrateurs"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des utilisateurs récupérée avec succès"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Non autorisé (rôle ADMIN requis)")
    })
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Récupérer un utilisateur par ID",
            description = "Récupère les détails d'un utilisateur spécifique par son ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur trouvé",
                    content = @Content(schema = @Schema(implementation = UserDto.class))),
            @ApiResponse(responseCode = "400", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<?> getUserById(
            @Parameter(description = "ID de l'utilisateur", example = "1", required = true)
            @PathVariable Long userId) {
        try {
            UserDto user = userService.getUserById(userId);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Utilisateur non trouvé",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Trouver un utilisateur par nom d'utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
            @ApiResponse(responseCode = "400", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<?> getUserByUsername(
            @Parameter(description = "Nom d'utilisateur", example = "john.doe", required = true)
            @PathVariable String username) {
        try {
            UserDto user = userService.getUserByUsername(username);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Utilisateur non trouvé",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Rechercher des utilisateurs")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recherche effectuée avec succès"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<List<UserDto>> searchUsers(
            @Parameter(description = "Mot-clé de recherche", example = "john", required = true)
            @RequestParam String keyword) {
        return ResponseEntity.ok(userService.searchUsers(keyword));
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur modifié avec succès"),
            @ApiResponse(responseCode = "400", description = "Erreur de validation ou données dupliquées"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<?> updateUser(
            @Parameter(description = "ID de l'utilisateur", example = "1", required = true)
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request) {
        try {
            UserDto updatedUser = userService.updateUser(userId, request);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Erreur lors de la modification de l'utilisateur",
                    "message", e.getMessage()
            ));
        }
    }

    @PutMapping("/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier les rôles d'un utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rôles modifiés avec succès"),
            @ApiResponse(responseCode = "400", description = "Utilisateur non trouvé ou rôle invalide"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<?> updateUserRoles(
            @Parameter(description = "ID de l'utilisateur", example = "1", required = true)
            @PathVariable Long userId,
            @Parameter(description = "Liste des noms de rôles", example = "[\"ROLE_USER\", \"ROLE_MODERATOR\"]")
            @RequestBody List<String> roles) {
        try {
            UserDto updatedUser = userService.updateUserRoles(userId, roles);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Erreur lors de la modification des rôles",
                    "message", e.getMessage()
            ));
        }
    }

    @PutMapping("/{userId}/password")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Changer le mot de passe d'un utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mot de passe modifié avec succès"),
            @ApiResponse(responseCode = "400", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<?> changePassword(
            @Parameter(description = "ID de l'utilisateur", example = "1", required = true)
            @PathVariable Long userId,
            @RequestBody Map<String, String> request) {
        try {
            String newPassword = request.get("newPassword");
            UserDto updatedUser = userService.changePassword(userId, newPassword);
            return ResponseEntity.ok(Map.of(
                    "message", "Mot de passe modifié avec succès",
                    "user", updatedUser
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Erreur lors du changement de mot de passe",
                    "message", e.getMessage()
            ));
        }
    }

    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activer/Désactiver un utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut modifié avec succès"),
            @ApiResponse(responseCode = "400", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<?> toggleUserStatus(
            @Parameter(description = "ID de l'utilisateur", example = "1", required = true)
            @PathVariable Long userId,
            @Parameter(description = "Statut à définir", example = "true")
            @RequestParam boolean enabled) {
        try {
            UserDto updatedUser = userService.toggleUserStatus(userId, enabled);
            String status = enabled ? "activé" : "désactivé";
            return ResponseEntity.ok(Map.of(
                    "message", "Utilisateur " + status + " avec succès",
                    "user", updatedUser
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Erreur lors du changement de statut",
                    "message", e.getMessage()
            ));
        }
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur supprimé avec succès"),
            @ApiResponse(responseCode = "400", description = "Utilisateur non trouvé ou suppression interdite"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<?> deleteUser(
            @Parameter(description = "ID de l'utilisateur", example = "1", required = true)
            @PathVariable Long userId) {
        try {
            userService.deleteUser(userId);
            return ResponseEntity.ok(Map.of(
                    "message", "Utilisateur supprimé avec succès",
                    "userId", userId
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Erreur lors de la suppression de l'utilisateur",
                    "message", e.getMessage()
            ));
        }
    }
}