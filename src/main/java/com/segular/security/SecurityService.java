package com.segular.security;

import com.segular.entities.core.User;
import com.segular.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SecurityService {

    private final UserRepository userRepository;

    /**
     * Vérifie si l'utilisateur courant est l'utilisateur spécifié ou un admin
     */
    public boolean isCurrentUserOrAdmin(Long userId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                log.warn("User not authenticated for userId: {}", userId);
                return false;
            }

            // Vérifier si c'est un admin
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

            if (isAdmin) {
                log.debug("Admin access granted for userId: {}", userId);
                return true;
            }

            // Vérifier si c'est l'utilisateur courant
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserDetails) {
                String currentUsername = ((UserDetails) principal).getUsername();
                User currentUser = userRepository.findByUsername(currentUsername)
                        .orElse(null);

                boolean isCurrentUser = currentUser != null && currentUser.getId().equals(userId);

                if (isCurrentUser) {
                    log.debug("User access granted for userId: {}", userId);
                } else {
                    log.warn("User ID mismatch: currentUserId={}, requestedUserId={}",
                            currentUser != null ? currentUser.getId() : "null", userId);
                }

                return isCurrentUser;
            }

            log.warn("Principal is not UserDetails: {}", principal.getClass().getSimpleName());
            return false;

        } catch (Exception e) {
            log.error("Error in security check for userId: {}", userId, e);
            return false;
        }
    }

    /**
     * Obtient l'ID de l'utilisateur courant
     */
    public Long getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof UserDetails) {
                    String username = ((UserDetails) principal).getUsername();
                    User user = userRepository.findByUsername(username).orElse(null);
                    return user != null ? user.getId() : null;
                }
            }
            return null;
        } catch (Exception e) {
            log.error("Error getting current user ID", e);
            return null;
        }
    }

    /**
     * Vérifie si l'utilisateur courant est un admin
     */
    public boolean isAdmin() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            return authentication != null && authentication.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        } catch (Exception e) {
            log.error("Error checking admin role", e);
            return false;
        }
    }

    /**
     * Obtient le nom d'utilisateur courant
     */
    public String getCurrentUsername() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof UserDetails) {
                    return ((UserDetails) principal).getUsername();
                }
            }
            return null;
        } catch (Exception e) {
            log.error("Error getting current username", e);
            return null;
        }
    }

    /**
     * Obtient l'utilisateur courant complet
     */
    public User getCurrentUser() {
        try {
            String username = getCurrentUsername();
            return username != null ? userRepository.findByUsername(username).orElse(null) : null;
        } catch (Exception e) {
            log.error("Error getting current user", e);
            return null;
        }
    }

    /**
     * Vérifie si l'utilisateur courant peut accéder à la ressource
     * (soit admin, soit propriétaire de la ressource)
     */
    public boolean canAccessUserResource(Long targetUserId) {
        return isCurrentUserOrAdmin(targetUserId);
    }
}