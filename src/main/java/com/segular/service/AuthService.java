package com.segular.service;

import com.segular.dto.AuthRequest;
import com.segular.dto.AuthResponse;
import com.segular.dto.RefreshTokenRequest;
import com.segular.dto.UserDto;
import com.segular.entities.core.User;
import com.segular.repository.UserRepository;
import com.segular.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;

    public AuthResponse authenticate(AuthRequest request) {
        String usernameOrEmail = request.getEmail();
        log.info("Tentative d'authentification pour: {}", usernameOrEmail);

        try {
            // ✅ Authenticate using username OR email
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            usernameOrEmail,
                            request.getPassword()
                    )
            );

            // ✅ Load user details (supports username or email)
            UserDetails userDetails = userDetailsService.loadUserByUsername(usernameOrEmail);

            // ✅ Generate tokens
            String accessToken = jwtService.generateToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            // ✅ Save refresh token
            refreshTokenService.saveRefreshToken(userDetails.getUsername(), refreshToken);

            // ✅ Load full user entity WITH ALL RELATIONS
            User user = loadUserWithRelations(usernameOrEmail);
            UserDto userDto = convertToUserDtoWithRelations(user);

            log.info("✅ Authentification réussie pour: {} ({} rôles, {} adresses, profil: {})",
                    userDto.getUsername(),
                    userDto.getRoles().size(),
                    userDto.getAddresses() != null ? userDto.getAddresses().size() : 0,
                    userDto.getProfile() != null ? "présent" : "absent");

            // ✅ Build response
            AuthResponse response = new AuthResponse();
            response.setAccessToken(accessToken);
            response.setRefreshToken(refreshToken);
            response.setTokenType("Bearer");
            response.setExpiresAt(LocalDateTime.now().plusSeconds(3600)); // 1 heure
            response.setUser(userDto);

            return response;

        } catch (BadCredentialsException e) {
            log.error("❌ Identifiants invalides pour: {}", usernameOrEmail);
            throw new BadCredentialsException("Nom d'utilisateur ou mot de passe incorrect");

        } catch (UsernameNotFoundException e) {
            log.error("❌ Utilisateur non trouvé: {}", usernameOrEmail);
            throw new UsernameNotFoundException("Aucun compte trouvé pour: " + usernameOrEmail);

        } catch (AuthenticationException e) {
            log.error("❌ Erreur d'authentification pour {}: {}", usernameOrEmail, e.getMessage());
            throw new BadCredentialsException("Échec de l'authentification: " + e.getMessage());
        }
    }

    /**
     * Charge l'utilisateur avec toutes ses relations (rôles, adresses, profil)
     */
    private User loadUserWithRelations(String usernameOrEmail) {
        // Essayer d'abord avec toutes les relations
        User user = userRepository.findByUsernameWithRolesAndProfileAndAddresses(usernameOrEmail)
                .orElseGet(() -> userRepository.findByEmailWithRolesAndProfileAndAddresses(usernameOrEmail)
                        .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé")));

        // Si les méthodes avec toutes les relations ne sont pas disponibles, charger séparément
        if (user.getAddresses() == null || user.getProfile() == null) {
            log.warn("Chargement séparé des relations pour l'utilisateur: {}", usernameOrEmail);
            user = userRepository.findByUsernameWithRoles(usernameOrEmail)
                    .orElseGet(() -> userRepository.findByEmailWithRoles(usernameOrEmail)
                            .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé")));

            // Forcer l'initialisation des collections LAZY
            if (user.getAddresses() != null) {
                user.getAddresses().size(); // Force initialization
            }
            if (user.getProfile() != null) {
                user.getProfile().getId(); // Force initialization
            }
        }

        return user;
    }

    /**
     * Convertit un User en UserDto avec toutes les relations
     */
    private UserDto convertToUserDtoWithRelations(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setUsername(user.getUsername());
        userDto.setEmail(user.getEmail());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setEnabled(user.isEnabled());
        userDto.setCreatedAt(user.getCreatedAt());
        userDto.setUpdatedAt(user.getUpdateAt());

        // ✅ Rôles
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            userDto.setRoles(user.getRoles().stream()
                    .map(role -> role.getName())
                    .collect(Collectors.toSet()));
        } else {
            userDto.setRoles(new java.util.HashSet<>());
        }

        // ✅ Adresses - convertir en List<AddressDto>
        if (user.getAddresses() != null && !user.getAddresses().isEmpty()) {
            userDto.setAddresses(user.getAddresses().stream()
                    .map(this::convertAddressToDto)
                    .collect(Collectors.toList()));
        } else {
            userDto.setAddresses(null); // null si pas d'adresses
        }

        // ✅ Profil utilisateur
        if (user.getProfile() != null) {
            userDto.setProfile(convertProfileToDto(user.getProfile()));
        }
        // Si pas de profil, la valeur reste null

        return userDto;
    }

    /**
     * Convertit une Address en AddressDto (SANS createdAt/updatedAt)
     */
    private com.segular.dto.AddressDto convertAddressToDto(com.segular.entities.core.Address address) {
        com.segular.dto.AddressDto dto = new com.segular.dto.AddressDto();
        dto.setId(address.getId());
        dto.setStreet(address.getStreet());
        dto.setCity(address.getCity());
        dto.setState(address.getState());
        dto.setPostalCode(address.getPostalCode());
        dto.setCountry(address.getCountry());
        dto.setPrimary(address.isPrimary());
        dto.setShippingAddress(address.isShippingAddress());
        dto.setBillingAddress(address.isBillingAddress());
        dto.setAddressType(address.getAddressType());
        dto.setLabel(address.getLabel());
        dto.setUserId(address.getUser().getId());
        // ❌ SUPPRIMÉ: createdAt et updatedAt
        return dto;
    }

    /**
     * Convertit un UserProfile en UserProfileDto
     */
    private com.segular.dto.UserProfileDto convertProfileToDto(com.segular.entities.core.UserProfile profile) {
        com.segular.dto.UserProfileDto dto = new com.segular.dto.UserProfileDto();
        dto.setId(profile.getId());
        dto.setProfilePictureUrl(profile.getProfilePictureUrl());
        dto.setBio(profile.getBio());
        dto.setDateOfBirth(profile.getDateOfBirth());
        dto.setGender(profile.getGender() != null ? profile.getGender().name() : null);
        dto.setWebsiteUrl(profile.getWebsiteUrl());
        dto.setCompanyName(profile.getCompanyName());
        dto.setJobTitle(profile.getJobTitle());
        dto.setUserId(profile.getUser().getId());

        // ✅ Social Links
        if (profile.getSocialLinks() != null) {
            com.segular.dto.UserProfileDto.SocialLinksDto socialLinksDto = new com.segular.dto.UserProfileDto.SocialLinksDto();
            socialLinksDto.setFacebookUrl(profile.getSocialLinks().getFacebookUrl());
            socialLinksDto.setTwitterUrl(profile.getSocialLinks().getTwitterUrl());
            socialLinksDto.setLinkedinUrl(profile.getSocialLinks().getLinkedinUrl());
            socialLinksDto.setInstagramUrl(profile.getSocialLinks().getInstagramUrl());
            dto.setSocialLinks(socialLinksDto);
        }

        // ✅ Preferences
        if (profile.getPreferences() != null) {
            com.segular.dto.UserProfileDto.PreferencesDto preferencesDto = new com.segular.dto.UserProfileDto.PreferencesDto();
            preferencesDto.setLanguage(profile.getPreferences().getLanguage());
            preferencesDto.setTimezone(profile.getPreferences().getTimezone());
            preferencesDto.setEmailNotifications(profile.getPreferences().isEmailNotifications());
            preferencesDto.setSmsNotifications(profile.getPreferences().isSmsNotifications());
            preferencesDto.setNewsletterSubscription(profile.getPreferences().isNewsletterSubscription());
            dto.setPreferences(preferencesDto);
        }

        return dto;
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        log.info("🔁 Rafraîchissement du token");

        try {
            String refreshToken = request.getRefreshToken();

            if (!refreshTokenService.validateRefreshToken(refreshToken)) {
                throw new RuntimeException("Refresh token invalide");
            }

            String username = jwtService.extractUsername(refreshToken);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            String newAccessToken = jwtService.generateToken(userDetails);
            String newRefreshToken = jwtService.generateRefreshToken(userDetails);
            refreshTokenService.saveRefreshToken(username, newRefreshToken);

            // ✅ Charger l'utilisateur avec toutes les relations pour le refresh aussi
            User user = loadUserWithRelations(username);
            UserDto userDto = convertToUserDtoWithRelations(user);

            AuthResponse response = new AuthResponse();
            response.setAccessToken(newAccessToken);
            response.setRefreshToken(newRefreshToken);
            response.setTokenType("Bearer");
            response.setExpiresAt(LocalDateTime.now().plusSeconds(3600));
            response.setUser(userDto);

            return response;

        } catch (Exception e) {
            log.error("❌ Erreur lors du rafraîchissement du token: {}", e.getMessage());
            throw new RuntimeException("Erreur lors du rafraîchissement du token: " + e.getMessage());
        }
    }

    public void logout(String username) {
        log.info("🔒 Déconnexion de l'utilisateur: {}", username);
        refreshTokenService.deleteRefreshToken(username);
        log.info("✅ Utilisateur déconnecté: {}", username);
    }

    public String getUsernameFromToken(String token) {
        try {
            return jwtService.extractUsername(token);
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'extraction du username du token: {}", e.getMessage());
            throw new RuntimeException("Token invalide");
        }
    }
}