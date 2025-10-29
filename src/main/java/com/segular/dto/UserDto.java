package com.segular.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) // ✅ N'inclut pas les champs null
@Schema(description = "User Data Transfer Object")
public class UserDto {

    @Schema(description = "Unique identifier of the user", example = "1")
    private Long id;

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Le nom d'utilisateur ne peut contenir que des lettres, chiffres et underscores")
    @Schema(description = "Unique username", example = "john_doe")
    private String username;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    @Schema(description = "User email address", example = "john.doe@example.com")
    private String email;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 50, message = "Le prénom ne peut pas dépasser 50 caractères")
    @Pattern(regexp = "^[a-zA-ZÀ-ÿ\\s\\-']+$", message = "Le prénom ne peut contenir que des lettres, espaces, tirets et apostrophes")
    @Schema(description = "User first name", example = "John")
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 50, message = "Le nom ne peut pas dépasser 50 caractères")
    @Pattern(regexp = "^[a-zA-ZÀ-ÿ\\s\\-']+$", message = "Le nom ne peut contenir que des lettres, espaces, tirets et apostrophes")
    @Schema(description = "User last name", example = "Doe")
    private String lastName;

    // Password field only for input (create/update), not for output
    @Schema(description = "User password (write-only)", example = "securePassword123!", accessMode = Schema.AccessMode.WRITE_ONLY)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String password;

    @Schema(description = "Whether the user account is enabled", example = "true")
    private boolean enabled;

    @Schema(description = "User roles", example = "[\"ROLE_USER\", \"ROLE_ADMIN\"]")
    private Set<String> roles;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Account creation timestamp", example = "2023-12-01 10:30:00")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Last account update timestamp", example = "2023-12-01 10:30:00")
    private LocalDateTime updatedAt;

    // ✅ AJOUT: Profil utilisateur (sera null si pas de profil)
    @Schema(description = "User profile")
    private UserProfileDto profile;

    // ✅ AJOUT: Adresses utilisateur (sera null si pas d'adresses)
    @Schema(description = "User addresses")
    private List<AddressDto> addresses;

    // Computed properties
    @Schema(description = "User full name", example = "John Doe")
    public String getFullName() {
        return (firstName != null ? firstName + " " : "") +
                (lastName != null ? lastName : "").trim();
    }

    @Schema(description = "Whether user has admin role", example = "true")
    public boolean isAdmin() {
        return roles != null && roles.stream().anyMatch(role -> role.equals("ROLE_ADMIN"));
    }
}