package com.segular.controller;

import com.segular.dto.AddressDto;
import com.segular.dto.UserProfileDto;
import com.segular.security.SecurityService;
import com.segular.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "APIs for managing user profiles and addresses")
public class UserProfileController { // Nom corrigé

    private final UserProfileService userProfileService;
    private final SecurityService securityService;

    // === ADDRESS ENDPOINTS (inchangés) ===

    @PostMapping("/{userId}/addresses")
    @Operation(summary = "Create a new address for user")
    public ResponseEntity<AddressDto> createAddress(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Valid @RequestBody AddressDto addressDto) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only create addresses for your own account");
        }

        AddressDto createdAddress = userProfileService.createAddress(userId, addressDto);
        return ResponseEntity.ok(createdAddress);
    }

    @GetMapping("/{userId}/addresses")
    @Operation(summary = "Get all addresses for user")
    public ResponseEntity<List<AddressDto>> getAllUserAddresses(
            @Parameter(description = "User ID") @PathVariable Long userId) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only view your own addresses");
        }

        List<AddressDto> addresses = userProfileService.getAllUserAddresses(userId);
        return ResponseEntity.ok(addresses);
    }

    @GetMapping("/{userId}/addresses/{addressId}")
    @Operation(summary = "Get specific address for user")
    public ResponseEntity<AddressDto> getAddressById(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Address ID") @PathVariable Long addressId) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only view your own addresses");
        }

        AddressDto address = userProfileService.getAddressById(userId, addressId);
        return ResponseEntity.ok(address);
    }

    @PutMapping("/{userId}/addresses/{addressId}")
    @Operation(summary = "Update address for user")
    public ResponseEntity<AddressDto> modifyAddress(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Address ID") @PathVariable Long addressId,
            @Valid @RequestBody AddressDto addressDto) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only update your own addresses");
        }

        AddressDto updatedAddress = userProfileService.modifyAddress(userId, addressId, addressDto);
        return ResponseEntity.ok(updatedAddress);
    }

    @DeleteMapping("/{userId}/addresses/{addressId}")
    @Operation(summary = "Delete address for user")
    public ResponseEntity<Void> removeAddress(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Address ID") @PathVariable Long addressId) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only delete your own addresses");
        }

        userProfileService.removeAddress(userId, addressId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/addresses/primary")
    @Operation(summary = "Get primary address for user")
    public ResponseEntity<AddressDto> getPrimaryUserAddress(
            @Parameter(description = "User ID") @PathVariable Long userId) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only view your own addresses");
        }

        AddressDto address = userProfileService.getPrimaryUserAddress(userId);
        return ResponseEntity.ok(address);
    }

    @GetMapping("/{userId}/addresses/shipping")
    @Operation(summary = "Get shipping addresses for user")
    public ResponseEntity<List<AddressDto>> getUserShippingAddresses(
            @Parameter(description = "User ID") @PathVariable Long userId) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only view your own addresses");
        }

        List<AddressDto> addresses = userProfileService.getUserShippingAddresses(userId);
        return ResponseEntity.ok(addresses);
    }

    @GetMapping("/{userId}/addresses/billing")
    @Operation(summary = "Get billing addresses for user")
    public ResponseEntity<List<AddressDto>> getUserBillingAddresses(
            @Parameter(description = "User ID") @PathVariable Long userId) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only view your own addresses");
        }

        List<AddressDto> addresses = userProfileService.getUserBillingAddresses(userId);
        return ResponseEntity.ok(addresses);
    }

    // === PROFILE ENDPOINTS - CORRIGÉS POUR OneToOne ===

    @PostMapping("/{userId}/profile")
    @Operation(summary = "Create a profile for user")
    public ResponseEntity<UserProfileDto> createUserProfile(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Valid @RequestBody UserProfileDto profileDto) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only create profiles for your own account");
        }

        UserProfileDto createdProfile = userProfileService.createUserProfile(userId, profileDto);
        return ResponseEntity.ok(createdProfile);
    }

    @GetMapping("/{userId}/profile")
    @Operation(summary = "Get user profile")
    public ResponseEntity<UserProfileDto> getUserProfile(
            @Parameter(description = "User ID") @PathVariable Long userId) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only view your own profile");
        }

        UserProfileDto profile = userProfileService.getUserProfile(userId);
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/{userId}/profile")
    @Operation(summary = "Update user profile")
    public ResponseEntity<UserProfileDto> updateUserProfile(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Valid @RequestBody UserProfileDto profileDto) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only update your own profile");
        }

        UserProfileDto updatedProfile = userProfileService.updateUserProfile(userId, profileDto);
        return ResponseEntity.ok(updatedProfile);
    }

    @DeleteMapping("/{userId}/profile")
    @Operation(summary = "Delete user profile")
    public ResponseEntity<Void> deleteUserProfile(
            @Parameter(description = "User ID") @PathVariable Long userId) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only delete your own profile");
        }

        userProfileService.deleteUserProfile(userId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{userId}/profile/picture")
    @Operation(summary = "Update profile picture")
    public ResponseEntity<UserProfileDto> updateUserProfilePicture(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Profile picture URL") @RequestParam String profilePictureUrl) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only update your own profile");
        }

        UserProfileDto updatedProfile = userProfileService.updateUserProfilePicture(userId, profilePictureUrl);
        return ResponseEntity.ok(updatedProfile);
    }

    @PatchMapping("/{userId}/profile/bio")
    @Operation(summary = "Update bio")
    public ResponseEntity<UserProfileDto> updateUserBio(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Biography text") @RequestParam String bio) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only update your own profile");
        }

        UserProfileDto updatedProfile = userProfileService.updateUserBio(userId, bio);
        return ResponseEntity.ok(updatedProfile);
    }

    @PatchMapping("/{userId}/profile/language")
    @Operation(summary = "Update language preference")
    public ResponseEntity<UserProfileDto> updateUserLanguagePreference(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Language code") @RequestParam String language) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only update your own profile");
        }

        UserProfileDto updatedProfile = userProfileService.updateUserLanguagePreference(userId, language);
        return ResponseEntity.ok(updatedProfile);
    }

    @PatchMapping("/{userId}/profile/timezone")
    @Operation(summary = "Update timezone preference")
    public ResponseEntity<UserProfileDto> updateUserTimezonePreference(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Timezone") @RequestParam String timezone) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only update your own profile");
        }

        UserProfileDto updatedProfile = userProfileService.updateUserTimezonePreference(userId, timezone);
        return ResponseEntity.ok(updatedProfile);
    }

    // === VÉRIFICATION ENDPOINTS - CORRIGÉS ===

    @GetMapping("/{userId}/profile/check")
    @Operation(summary = "Check if user has a profile")
    public ResponseEntity<Boolean> checkUserHasProfile(
            @Parameter(description = "User ID") @PathVariable Long userId) {

        if (!securityService.isCurrentUserOrAdmin(userId)) {
            throw new AccessDeniedException("You can only check your own profile");
        }

        boolean hasProfile = userProfileService.checkUserHasProfile(userId);
        return ResponseEntity.ok(hasProfile);
    }

    // === ADMIN ONLY ENDPOINTS (inchangés) ===

    @GetMapping("/profiles/search")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Search profiles across all users")
    public ResponseEntity<List<UserProfileDto>> searchUserProfiles(
            @Parameter(description = "Search term") @RequestParam String searchTerm) {
        List<UserProfileDto> profiles = userProfileService.searchUserProfiles(searchTerm);
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/profiles/newsletter-subscribers")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all newsletter subscribers")
    public ResponseEntity<List<UserProfileDto>> getAllNewsletterSubscribers() {
        List<UserProfileDto> subscribers = userProfileService.getAllNewsletterSubscribers();
        return ResponseEntity.ok(subscribers);
    }

    @GetMapping("/profiles/gender/{gender}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get profiles by gender")
    public ResponseEntity<List<UserProfileDto>> getProfilesByGender(
            @Parameter(description = "Gender") @PathVariable String gender) {
        List<UserProfileDto> profiles = userProfileService.getProfilesByGender(gender);
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/profiles/company")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get profiles by company name")
    public ResponseEntity<List<UserProfileDto>> getProfilesByCompanyName(
            @Parameter(description = "Company name") @RequestParam String companyName) {
        List<UserProfileDto> profiles = userProfileService.getProfilesByCompanyName(companyName);
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/profiles/job-title")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get profiles by job title")
    public ResponseEntity<List<UserProfileDto>> getProfilesByJobTitle(
            @Parameter(description = "Job title") @RequestParam String jobTitle) {
        List<UserProfileDto> profiles = userProfileService.getProfilesByJobTitle(jobTitle);
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/profiles/birth-date")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get profiles by birth date")
    public ResponseEntity<List<UserProfileDto>> getProfilesByBirthDate(
            @Parameter(description = "Birth date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfBirth) {
        List<UserProfileDto> profiles = userProfileService.getProfilesByBirthDate(dateOfBirth);
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/profiles/born-after")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get profiles born after date")
    public ResponseEntity<List<UserProfileDto>> getProfilesBornAfterDate(
            @Parameter(description = "Date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<UserProfileDto> profiles = userProfileService.getProfilesBornAfterDate(date);
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/profiles/born-before")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get profiles born before date")
    public ResponseEntity<List<UserProfileDto>> getProfilesBornBeforeDate(
            @Parameter(description = "Date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<UserProfileDto> profiles = userProfileService.getProfilesBornBeforeDate(date);
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/profiles/with-website")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get profiles with website")
    public ResponseEntity<List<UserProfileDto>> getProfilesWithWebsite() {
        List<UserProfileDto> profiles = userProfileService.getProfilesWithWebsite();
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/profiles/with-picture")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get profiles with profile picture")
    public ResponseEntity<List<UserProfileDto>> getProfilesWithProfilePicture() {
        List<UserProfileDto> profiles = userProfileService.getProfilesWithProfilePicture();
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/profiles/stats/gender")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get profile count by gender")
    public ResponseEntity<Map<String, Long>> getProfileCountByGender() {
        Map<String, Long> stats = userProfileService.getProfileCountByGender();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/profiles/language")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get profiles by language preference")
    public ResponseEntity<List<UserProfileDto>> getProfilesByLanguagePreference(
            @Parameter(description = "Language code") @RequestParam String language) {
        List<UserProfileDto> profiles = userProfileService.getProfilesByLanguagePreference(language);
        return ResponseEntity.ok(profiles);
    }
}