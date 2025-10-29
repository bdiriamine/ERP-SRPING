package com.segular.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User Profile Data Transfer Object")
public class UserProfileDto {
    @Schema(description = "Unique identifier of the profile", example = "1")
    private Long id;

    @Schema(description = "Profile picture URL", example = "https://example.com/avatar.jpg")
    private String profilePictureUrl;

    @Schema(description = "User biography", example = "Développeur passionné...")
    private String bio;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Date of birth", example = "1990-01-15")
    private LocalDate dateOfBirth;

    @Schema(description = "Gender", example = "MALE", allowableValues = {"MALE", "FEMALE", "OTHER", "PREFER_NOT_TO_SAY"})
    private String gender;

    @Schema(description = "Website URL", example = "https://mon-site.com")
    private String websiteUrl;

    @Schema(description = "Company name", example = "Tech Corp")
    private String companyName;

    @Schema(description = "Job title", example = "Software Engineer")
    private String jobTitle;

    @Schema(description = "Social links")
    private SocialLinksDto socialLinks;

    @Schema(description = "User preferences")
    private PreferencesDto preferences;

    @Schema(description = "Whether this is the main profile", example = "true")
    private boolean mainProfile;

    @Schema(description = "User ID who owns this profile")
    private Long userId;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SocialLinksDto {
        @Schema(description = "Facebook URL")
        private String facebookUrl;

        @Schema(description = "Twitter URL")
        private String twitterUrl;

        @Schema(description = "LinkedIn URL")
        private String linkedinUrl;

        @Schema(description = "Instagram URL")
        private String instagramUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PreferencesDto {
        @Schema(description = "Language preference", example = "fr")
        private String language;

        @Schema(description = "Timezone", example = "Europe/Paris")
        private String timezone;

        @Schema(description = "Email notifications enabled", example = "true")
        private boolean emailNotifications;

        @Schema(description = "SMS notifications enabled", example = "false")
        private boolean smsNotifications;

        @Schema(description = "Newsletter subscription", example = "true")
        private boolean newsletterSubscription;
    }
}