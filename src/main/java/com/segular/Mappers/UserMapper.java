package com.segular.Mappers;

import com.segular.dto.CreateUserRequest;
import com.segular.dto.UserDto;
import com.segular.entities.core.User;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }

        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setUsername(user.getUsername());
        userDto.setEmail(user.getEmail());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setEnabled(user.isEnabled());
        userDto.setCreatedAt(user.getCreatedAt());
        userDto.setUpdatedAt(user.getUpdateAt());

        // ✅ CORRECTION: Mapping correct des rôles
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            userDto.setRoles(user.getRoles().stream()
                    .map(role -> {
                        System.out.println("🔍 Mapping rôle: " + role.getName()); // Debug
                        return role.getName();
                    })
                    .collect(Collectors.toSet()));
        } else {
            System.out.println("⚠️ Aucun rôle trouvé pour l'utilisateur: " + user.getUsername());
            userDto.setRoles(new java.util.HashSet<>()); // ✅ Initialiser avec Set vide au lieu de null
        }

        System.out.println("✅ UserDto créé avec " + userDto.getRoles().size() + " rôles");
        return userDto;
    }

    public User toEntity(UserDto userDto) {
        if (userDto == null) {
            return null;
        }

        User user = new User();
        user.setId(userDto.getId());
        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        // NE PAS setter le password ici
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setEnabled(userDto.isEnabled());
        // Les rôles sont gérés séparément

        return user;
    }

    public User toEntity(CreateUserRequest request) {
        if (request == null) {
            return null;
        }

        return User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .enabled(true)
                .build();
    }
}