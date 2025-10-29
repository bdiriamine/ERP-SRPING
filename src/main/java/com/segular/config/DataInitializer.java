package com.segular.config;


import com.segular.entities.core.Role;
import com.segular.entities.core.User;
import com.segular.repository.RoleRepository;
import com.segular.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Vérifier si les données existent déjà
        if (roleRepository.count() == 0) {
            initializeRoles();
        }

        if (userRepository.count() == 0) {
            initializeUsers();
        }
    }

    private void initializeRoles() {
        // Créer les rôles
        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");
        adminRole.setDescription("Administrateur système");

        Role userRole = new Role();
        userRole.setName("ROLE_USER");
        userRole.setDescription("Utilisateur standard");

        Role managerRole = new Role();
        managerRole.setName("ROLE_MANAGER");
        managerRole.setDescription("Gestionnaire");

        roleRepository.saveAll(Arrays.asList(adminRole, userRole, managerRole));
        System.out.println("✅ Rôles initialisés avec succès");
    }

    private void initializeUsers() {
        // Trouver les rôles
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("Rôle ADMIN non trouvé"));
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Rôle USER non trouvé"));

        // Créer l'admin
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@segular.com");
        admin.setPassword(passwordEncoder.encode("password"));
        admin.setFirstName("Admin");
        admin.setLastName("System");
        admin.setEnabled(true);
        admin.setRoles(new HashSet<>(Arrays.asList(adminRole, userRole)));

        // Créer l'utilisateur standard
        User user = new User();
        user.setUsername("user");
        user.setEmail("user@segular.com");
        user.setPassword(passwordEncoder.encode("password"));
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEnabled(true);
        user.setRoles(new HashSet<>(Arrays.asList(userRole)));

        userRepository.saveAll(Arrays.asList(admin, user));
        System.out.println("✅ Utilisateurs initialisés avec succès");
    }
}