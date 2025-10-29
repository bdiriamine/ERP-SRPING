package com.segular.service;

import com.segular.Mappers.UserMapper;
import com.segular.dto.CreateUserRequest;
import com.segular.dto.UpdateUserRequest;
import com.segular.dto.UserDto;
import com.segular.entities.core.User;
import com.segular.entities.core.Role;
import com.segular.repository.UserRepository;
import com.segular.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    // ✅ Existing methods...

    public UserDto createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Le nom d'utilisateur existe déjà: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("L'email existe déjà: " + request.getEmail());
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Rôle ROLE_USER non trouvé dans la base de données"));

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);

        User savedUser = userRepository.save(user);
        log.info("Utilisateur créé avec succès: {}", savedUser.getUsername());

        return userMapper.toDto(savedUser);
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    public UserDto getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId));
        return userMapper.toDto(user);
    }

    // ✅ NEW: Find user by username
    public UserDto getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + username));
        return userMapper.toDto(user);
    }

    // ✅ NEW: Find user by email
    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email: " + email));
        return userMapper.toDto(user);
    }

    // ✅ NEW: Get user entity by username (for authentication)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // ✅ NEW: Get user entity by email (for authentication)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // ✅ NEW: Check if password matches
    public boolean checkPassword(Long userId, String rawPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId));
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }

    // ✅ NEW: Change password
    public UserDto changePassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId));

        user.setPassword(passwordEncoder.encode(newPassword));
        User updatedUser = userRepository.save(user);

        log.info("Mot de passe modifié pour l'utilisateur: {}", updatedUser.getUsername());
        return userMapper.toDto(updatedUser);
    }

    // ✅ NEW: Reset password
    public UserDto resetPassword(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId));

        // Generate a temporary password or set a default one
        String temporaryPassword = passwordEncoder.encode("tempPassword123");
        user.setPassword(temporaryPassword);

        User updatedUser = userRepository.save(user);
        log.info("Mot de passe réinitialisé pour l'utilisateur: {}", updatedUser.getUsername());

        return userMapper.toDto(updatedUser);
    }

    public UserDto updateUser(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId));

        // Vérifier l'unicité de l'email si modifié
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmailAndIdNot(request.getEmail(), userId)) {
                throw new RuntimeException("L'email existe déjà: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        // Vérifier l'unicité du username si modifié
        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsernameAndIdNot(request.getUsername(), userId)) {
                throw new RuntimeException("Le nom d'utilisateur existe déjà: " + request.getUsername());
            }
            user.setUsername(request.getUsername());
        }

        // Mettre à jour les autres champs
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }


        User updatedUser = userRepository.save(user);
        log.info("Utilisateur mis à jour avec succès: {}", updatedUser.getUsername());

        return userMapper.toDto(updatedUser);
    }

    public UserDto updateUserRoles(Long userId, List<String> roleNames) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId));

        Set<Role> newRoles = resolveRoles(new HashSet<>(roleNames));
        user.setRoles(newRoles);

        User updatedUser = userRepository.save(user);
        log.info("Rôles mis à jour pour l'utilisateur {}: {}", updatedUser.getUsername(), roleNames);

        return userMapper.toDto(updatedUser);
    }

    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId));

        // Empêcher la suppression de l'admin principal si nécessaire
        if ("admin".equals(user.getUsername())) {
            throw new RuntimeException("Impossible de supprimer le compte administrateur principal");
        }

        userRepository.delete(user);
        log.info("Utilisateur supprimé avec succès: {}", user.getUsername());
    }

    public UserDto toggleUserStatus(Long userId, boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId));

        user.setEnabled(enabled);
        User updatedUser = userRepository.save(user);

        String status = enabled ? "activé" : "désactivé";
        log.info("Statut de l'utilisateur {} mis à jour: {}", updatedUser.getUsername(), status);

        return userMapper.toDto(updatedUser);
    }

    // ✅ NEW: Search users by various criteria
    public List<UserDto> searchUsers(String keyword) {
        return userRepository.findAll().stream()
                .filter(user -> user.getUsername().contains(keyword) ||
                        user.getEmail().contains(keyword) ||
                        user.getFirstName().contains(keyword) ||
                        user.getLastName().contains(keyword))
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    // ✅ NEW: Count total users
    public long countUsers() {
        return userRepository.count();
    }

    // ✅ NEW: Count enabled/disabled users
    public long countUsersByStatus(boolean enabled) {
        return userRepository.findAll().stream()
                .filter(user -> user.isEnabled() == enabled)
                .count();
    }

    private Set<Role> resolveRoles(Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            return Set.of(roleRepository.findByName("ROLE_USER")
                    .orElseThrow(() -> new RuntimeException("Rôle ROLE_USER non trouvé")));
        }

        return roleNames.stream()
                .map(roleName -> roleRepository.findByName(roleName)
                        .orElseThrow(() -> new RuntimeException("Rôle non trouvé: " + roleName)))
                .collect(Collectors.toSet());
    }



}