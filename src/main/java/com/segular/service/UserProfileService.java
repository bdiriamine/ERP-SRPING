package com.segular.service;

import com.segular.dto.AddressDto;
import com.segular.dto.UserProfileDto;
import com.segular.entities.core.Address;
import com.segular.entities.core.User;
import com.segular.entities.core.UserProfile;
import com.segular.exception.*;
import com.segular.repository.AddressRepository;
import com.segular.repository.UserProfileRepository;
import com.segular.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final AddressRepository addressRepository;

    // === GESTION DES ADRESSES ===

    @Transactional
    public AddressDto createAddress(Long userId, AddressDto addressDto) {
        log.info("Creating address for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        Address address = mapToAddressEntity(addressDto);

        if (user.getAddresses().isEmpty()) {
            address.setPrimary(true);
            address.setShippingAddress(true);
            address.setBillingAddress(true);
            log.info("First address configured as primary, shipping, and billing");
        }

        if (addressDto.isPrimary()) {
            user.getAddresses().forEach(addr -> addr.setPrimary(false));
        }

        if (addressDto.isShippingAddress()) {
            user.getAddresses().forEach(addr -> addr.setShippingAddress(false));
        }

        if (addressDto.isBillingAddress()) {
            user.getAddresses().forEach(addr -> addr.setBillingAddress(false));
        }

        user.addAddress(address);
        Address savedAddress = addressRepository.save(address);
        log.info("Address created successfully with ID: {}", savedAddress.getId());

        return mapToAddressDto(savedAddress);
    }

    @Transactional(readOnly = true)
    public List<AddressDto> getAllUserAddresses(Long userId) {
        log.debug("Retrieving all addresses for user ID: {}", userId);
        return addressRepository.findByUserId(userId)
                .stream()
                .map(this::mapToAddressDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AddressDto getAddressById(Long userId, Long addressId) {
        log.debug("Retrieving address ID: {} for user ID: {}", addressId, userId);
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new AddressNotFoundException("Address not found with id: " + addressId + " for user: " + userId));
        return mapToAddressDto(address);
    }

    @Transactional
    public AddressDto modifyAddress(Long userId, Long addressId, AddressDto addressDto) {
        log.info("Modifying address ID: {} for user ID: {}", addressId, userId);

        Address existingAddress = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new AddressNotFoundException("Address not found with id: " + addressId + " for user: " + userId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        if (addressDto.isPrimary() && !existingAddress.isPrimary()) {
            user.getAddresses().forEach(addr -> {
                if (!addr.getId().equals(addressId)) {
                    addr.setPrimary(false);
                }
            });
        }

        if (addressDto.isShippingAddress() && !existingAddress.isShippingAddress()) {
            user.getAddresses().forEach(addr -> {
                if (!addr.getId().equals(addressId)) {
                    addr.setShippingAddress(false);
                }
            });
        }

        if (addressDto.isBillingAddress() && !existingAddress.isBillingAddress()) {
            user.getAddresses().forEach(addr -> {
                if (!addr.getId().equals(addressId)) {
                    addr.setBillingAddress(false);
                }
            });
        }

        updateAddressFromDto(existingAddress, addressDto);
        Address updatedAddress = addressRepository.save(existingAddress);
        log.info("Address modified successfully");

        return mapToAddressDto(updatedAddress);
    }

    @Transactional
    public void removeAddress(Long userId, Long addressId) {
        log.info("Removing address ID: {} for user ID: {}", addressId, userId);

        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new AddressNotFoundException("Address not found with id: " + addressId + " for user: " + userId));

        User user = address.getUser();
        user.removeAddress(address);
        addressRepository.delete(address);
        log.info("Address removed successfully");
    }

    @Transactional(readOnly = true)
    public AddressDto getPrimaryUserAddress(Long userId) {
        log.debug("Retrieving primary address for user ID: {}", userId);
        Address address = addressRepository.findPrimaryAddressByUserId(userId)
                .orElseThrow(() -> new AddressNotFoundException("Primary address not found for user: " + userId));
        return mapToAddressDto(address);
    }

    @Transactional(readOnly = true)
    public List<AddressDto> getUserShippingAddresses(Long userId) {
        log.debug("Retrieving shipping addresses for user ID: {}", userId);
        return addressRepository.findByUserIdAndShippingAddressTrue(userId)
                .stream()
                .map(this::mapToAddressDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AddressDto> getUserBillingAddresses(Long userId) {
        log.debug("Retrieving billing addresses for user ID: {}", userId);
        return addressRepository.findByUserIdAndBillingAddressTrue(userId)
                .stream()
                .map(this::mapToAddressDto)
                .collect(Collectors.toList());
    }

    // === GESTION DES PROFILS UTILISATEURS ===

    @Transactional
    public UserProfileDto createUserProfile(Long userId, UserProfileDto profileDto) {
        log.info("Creating profile for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        if (userProfileRepository.existsByUserId(userId)) {
            throw new ProfileAlreadyExistsException(
                    "User with ID " + userId + " already has a profile. " +
                            "Use PUT /api/users/" + userId + "/profile to update the existing profile."
            );
        }

        UserProfile profile = mapToUserProfileEntity(profileDto);
        profile.setUser(user);

        UserProfile savedProfile = userProfileRepository.save(profile);

        user.setProfile(savedProfile);
        userRepository.save(user);

        log.info("Profile created successfully with ID: {}", savedProfile.getId());
        return mapToUserProfileDto(savedProfile);
    }

    @Transactional(readOnly = true)
    public UserProfileDto getUserProfile(Long userId) {
        log.debug("Retrieving profile for user ID: {}", userId);
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException("Profile not found for user: " + userId));
        return mapToUserProfileDto(profile);
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfileById(Long profileId) {
        log.debug("Retrieving profile ID: {}", profileId);
        UserProfile profile = userProfileRepository.findById(profileId)
                .orElseThrow(() -> new ProfileNotFoundException("Profile not found with id: " + profileId));
        return mapToUserProfileDto(profile);
    }

    @Transactional
    public UserProfileDto updateUserProfile(Long userId, UserProfileDto profileDto) {
        log.info("Updating profile for user ID: {}", userId);

        UserProfile existingProfile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException("Profile not found for user: " + userId));

        updateProfileFromDto(existingProfile, profileDto);
        UserProfile updatedProfile = userProfileRepository.save(existingProfile);
        log.info("Profile updated successfully");

        return mapToUserProfileDto(updatedProfile);
    }

    @Transactional
    public void deleteUserProfile(Long userId) {
        log.info("Deleting profile for user ID: {}", userId);

        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException("Profile not found for user: " + userId));

        User user = profile.getUser();
        if (user != null) {
            user.setProfile(null);
            userRepository.save(user);
        }

        userProfileRepository.delete(profile);
        log.info("Profile deleted successfully");
    }

    @Transactional(readOnly = true)
    public UserProfileDto getUserProfileByUserId(Long userId) {
        return getUserProfile(userId);
    }

    @Transactional
    public UserProfileDto updateUserProfilePicture(Long userId, String profilePictureUrl) {
        log.info("Updating profile picture for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        int updated = userProfileRepository.updateProfilePicture(user, profilePictureUrl);
        if (updated == 0) {
            throw new ProfileNotFoundException("No profile found for user: " + userId);
        }

        UserProfile updatedProfile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException("Failed to retrieve updated profile for user: " + userId));

        return mapToUserProfileDto(updatedProfile);
    }

    @Transactional
    public UserProfileDto updateUserBio(Long userId, String bio) {
        log.info("Updating bio for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        int updated = userProfileRepository.updateBio(user, bio);
        if (updated == 0) {
            throw new ProfileNotFoundException("No profile found for user: " + userId);
        }

        UserProfile updatedProfile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException("Failed to retrieve updated profile for user: " + userId));

        return mapToUserProfileDto(updatedProfile);
    }

    // === MÉTHODES MANQUANTES - AJOUTÉES ===

    @Transactional
    public UserProfileDto updateUserLanguagePreference(Long userId, String language) {
        log.info("Updating language preference for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        int updated = userProfileRepository.updateLanguagePreference(user, language);
        if (updated == 0) {
            throw new ProfileNotFoundException("No profile found for user: " + userId);
        }

        UserProfile updatedProfile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException("Failed to retrieve updated profile for user: " + userId));

        return mapToUserProfileDto(updatedProfile);
    }

    @Transactional
    public UserProfileDto updateUserTimezonePreference(Long userId, String timezone) {
        log.info("Updating timezone preference for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        int updated = userProfileRepository.updateTimezonePreference(user, timezone);
        if (updated == 0) {
            throw new ProfileNotFoundException("No profile found for user: " + userId);
        }

        UserProfile updatedProfile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException("Failed to retrieve updated profile for user: " + userId));

        return mapToUserProfileDto(updatedProfile);
    }

    @Transactional(readOnly = true)
    public boolean checkUserHasProfile(Long userId) {
        log.debug("Checking if user ID: {} has a profile", userId);
        return userProfileRepository.existsByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> searchUserProfiles(String searchTerm) {
        log.debug("Searching profiles with term: {}", searchTerm);
        return userProfileRepository.searchProfiles(searchTerm)
                .stream()
                .map(this::mapToUserProfileDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getAllNewsletterSubscribers() {
        log.debug("Retrieving all newsletter subscribers");
        return userProfileRepository.findNewsletterSubscribers()
                .stream()
                .map(this::mapToUserProfileDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteUserProfileByUserId(Long userId) {
        log.info("Deleting profile for user ID: {} using query", userId);
        userProfileRepository.deleteByUserId(userId);
        log.info("Profile deleted successfully");
    }

    // === MÉTHODES ADMIN ===

    @Transactional(readOnly = true)
    public List<UserProfileDto> getProfilesByGender(String gender) {
        log.debug("Retrieving profiles by gender: {}", gender);
        try {
            UserProfile.Gender genderEnum = UserProfile.Gender.valueOf(gender.toUpperCase());
            return userProfileRepository.findByGender(genderEnum)
                    .stream()
                    .map(this::mapToUserProfileDto)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid gender: " + gender);
        }
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getProfilesByCompanyName(String companyName) {
        log.debug("Retrieving profiles by company: {}", companyName);
        return userProfileRepository.findByCompanyNameContainingIgnoreCase(companyName)
                .stream()
                .map(this::mapToUserProfileDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getProfilesByJobTitle(String jobTitle) {
        log.debug("Retrieving profiles by job title: {}", jobTitle);
        return userProfileRepository.findByJobTitleContainingIgnoreCase(jobTitle)
                .stream()
                .map(this::mapToUserProfileDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getProfilesByBirthDate(LocalDate dateOfBirth) {
        log.debug("Retrieving profiles by birth date: {}", dateOfBirth);
        return userProfileRepository.findByDateOfBirth(dateOfBirth)
                .stream()
                .map(this::mapToUserProfileDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getProfilesBornAfterDate(LocalDate date) {
        log.debug("Retrieving profiles born after: {}", date);
        return userProfileRepository.findByDateOfBirthAfter(date)
                .stream()
                .map(this::mapToUserProfileDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getProfilesBornBeforeDate(LocalDate date) {
        log.debug("Retrieving profiles born before: {}", date);
        return userProfileRepository.findByDateOfBirthBefore(date)
                .stream()
                .map(this::mapToUserProfileDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getProfilesWithWebsite() {
        log.debug("Retrieving profiles with website");
        return userProfileRepository.findByWebsiteUrlIsNotNull()
                .stream()
                .map(this::mapToUserProfileDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getProfilesWithProfilePicture() {
        log.debug("Retrieving profiles with profile picture");
        return userProfileRepository.findByProfilePictureUrlIsNotNull()
                .stream()
                .map(this::mapToUserProfileDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getProfileCountByGender() {
        log.debug("Retrieving profile count by gender");
        return userProfileRepository.countByGender()
                .stream()
                .collect(Collectors.toMap(
                        result -> ((UserProfile.Gender) result[0]).name(),
                        result -> (Long) result[1]
                ));
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getProfilesByLanguagePreference(String language) {
        log.debug("Retrieving profiles by language: {}", language);
        return userProfileRepository.findByPreferencesLanguage(language)
                .stream()
                .map(this::mapToUserProfileDto)
                .collect(Collectors.toList());
    }

    // === MAPPERS ===

    private AddressDto mapToAddressDto(Address address) {
        return AddressDto.builder()
                .id(address.getId())
                .street(address.getStreet())
                .city(address.getCity())
                .postalCode(address.getPostalCode())
                .country(address.getCountry())
                .state(address.getState())
                .primary(address.isPrimary())
                .shippingAddress(address.isShippingAddress())
                .billingAddress(address.isBillingAddress())
                .addressType(address.getAddressType())
                .label(address.getLabel())
                .userId(address.getUser().getId())
                .build();
    }

    private Address mapToAddressEntity(AddressDto dto) {
        return Address.builder()
                .street(dto.getStreet())
                .city(dto.getCity())
                .postalCode(dto.getPostalCode())
                .country(dto.getCountry())
                .state(dto.getState())
                .primary(dto.isPrimary())
                .shippingAddress(dto.isShippingAddress())
                .billingAddress(dto.isBillingAddress())
                .addressType(dto.getAddressType())
                .label(dto.getLabel())
                .build();
    }

    private void updateAddressFromDto(Address address, AddressDto dto) {
        address.setStreet(dto.getStreet());
        address.setCity(dto.getCity());
        address.setPostalCode(dto.getPostalCode());
        address.setCountry(dto.getCountry());
        address.setState(dto.getState());
        address.setPrimary(dto.isPrimary());
        address.setShippingAddress(dto.isShippingAddress());
        address.setBillingAddress(dto.isBillingAddress());
        address.setAddressType(dto.getAddressType());
        address.setLabel(dto.getLabel());
    }

    private UserProfileDto mapToUserProfileDto(UserProfile profile) {
        UserProfileDto.UserProfileDtoBuilder builder = UserProfileDto.builder()
                .id(profile.getId())
                .profilePictureUrl(profile.getProfilePictureUrl())
                .bio(profile.getBio())
                .dateOfBirth(profile.getDateOfBirth())
                .gender(profile.getGender() != null ? profile.getGender().name() : null)
                .websiteUrl(profile.getWebsiteUrl())
                .companyName(profile.getCompanyName())
                .jobTitle(profile.getJobTitle())
                .userId(profile.getUser().getId());

        if (profile.getSocialLinks() != null) {
            builder.socialLinks(UserProfileDto.SocialLinksDto.builder()
                    .facebookUrl(profile.getSocialLinks().getFacebookUrl())
                    .twitterUrl(profile.getSocialLinks().getTwitterUrl())
                    .linkedinUrl(profile.getSocialLinks().getLinkedinUrl())
                    .instagramUrl(profile.getSocialLinks().getInstagramUrl())
                    .build());
        }

        if (profile.getPreferences() != null) {
            builder.preferences(UserProfileDto.PreferencesDto.builder()
                    .language(profile.getPreferences().getLanguage())
                    .timezone(profile.getPreferences().getTimezone())
                    .emailNotifications(profile.getPreferences().isEmailNotifications())
                    .smsNotifications(profile.getPreferences().isSmsNotifications())
                    .newsletterSubscription(profile.getPreferences().isNewsletterSubscription())
                    .build());
        }

        return builder.build();
    }

    private UserProfile mapToUserProfileEntity(UserProfileDto dto) {
        UserProfile.UserProfileBuilder builder = UserProfile.builder()
                .profilePictureUrl(dto.getProfilePictureUrl())
                .bio(dto.getBio())
                .dateOfBirth(dto.getDateOfBirth())
                .gender(dto.getGender() != null ? UserProfile.Gender.valueOf(dto.getGender()) : null)
                .websiteUrl(dto.getWebsiteUrl())
                .companyName(dto.getCompanyName())
                .jobTitle(dto.getJobTitle());

        if (dto.getSocialLinks() != null) {
            builder.socialLinks(UserProfile.SocialLinks.builder()
                    .facebookUrl(dto.getSocialLinks().getFacebookUrl())
                    .twitterUrl(dto.getSocialLinks().getTwitterUrl())
                    .linkedinUrl(dto.getSocialLinks().getLinkedinUrl())
                    .instagramUrl(dto.getSocialLinks().getInstagramUrl())
                    .build());
        }

        if (dto.getPreferences() != null) {
            builder.preferences(UserProfile.Preferences.builder()
                    .language(dto.getPreferences().getLanguage())
                    .timezone(dto.getPreferences().getTimezone())
                    .emailNotifications(dto.getPreferences().isEmailNotifications())
                    .smsNotifications(dto.getPreferences().isSmsNotifications())
                    .newsletterSubscription(dto.getPreferences().isNewsletterSubscription())
                    .build());
        }

        return builder.build();
    }

    private void updateProfileFromDto(UserProfile profile, UserProfileDto dto) {
        profile.setProfilePictureUrl(dto.getProfilePictureUrl());
        profile.setBio(dto.getBio());
        profile.setDateOfBirth(dto.getDateOfBirth());
        profile.setGender(dto.getGender() != null ? UserProfile.Gender.valueOf(dto.getGender()) : null);
        profile.setWebsiteUrl(dto.getWebsiteUrl());
        profile.setCompanyName(dto.getCompanyName());
        profile.setJobTitle(dto.getJobTitle());

        if (dto.getSocialLinks() != null) {
            if (profile.getSocialLinks() == null) {
                profile.setSocialLinks(new UserProfile.SocialLinks());
            }
            profile.getSocialLinks().setFacebookUrl(dto.getSocialLinks().getFacebookUrl());
            profile.getSocialLinks().setTwitterUrl(dto.getSocialLinks().getTwitterUrl());
            profile.getSocialLinks().setLinkedinUrl(dto.getSocialLinks().getLinkedinUrl());
            profile.getSocialLinks().setInstagramUrl(dto.getSocialLinks().getInstagramUrl());
        }

        if (dto.getPreferences() != null) {
            if (profile.getPreferences() == null) {
                profile.setPreferences(new UserProfile.Preferences());
            }
            profile.getPreferences().setLanguage(dto.getPreferences().getLanguage());
            profile.getPreferences().setTimezone(dto.getPreferences().getTimezone());
            profile.getPreferences().setEmailNotifications(dto.getPreferences().isEmailNotifications());
            profile.getPreferences().setSmsNotifications(dto.getPreferences().isSmsNotifications());
            profile.getPreferences().setNewsletterSubscription(dto.getPreferences().isNewsletterSubscription());
        }
    }
}