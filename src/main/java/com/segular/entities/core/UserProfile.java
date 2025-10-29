package com.segular.entities.core;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "profile_picture_url")
    private String profilePictureUrl;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(name = "website_url")
    private String websiteUrl;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "job_title")
    private String jobTitle;

    @Embedded
    private SocialLinks socialLinks;

    @Embedded
    private Preferences preferences;

    // CHANGEMENT : Plus besoin de mainProfile car un seul profil par user
    // @Column(name = "main_profile")
    // private boolean mainProfile = false;

    // CHANGEMENT : OneToOne au lieu de ManyToOne
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false) // unique=true garantit un seul profil par user
    private User user;

    public enum Gender {
        MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY
    }

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SocialLinks {
        @Column(name = "facebook_url")
        private String facebookUrl;

        @Column(name = "twitter_url")
        private String twitterUrl;

        @Column(name = "linkedin_url")
        private String linkedinUrl;

        @Column(name = "instagram_url")
        private String instagramUrl;
    }

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Preferences {
        private String language;
        private String timezone;

        @Column(name = "email_notifications")
        @Builder.Default
        private boolean emailNotifications = true;

        @Column(name = "sms_notifications")
        @Builder.Default
        private boolean smsNotifications = false;

        @Column(name = "newsletter_subscription")
        @Builder.Default
        private boolean newsletterSubscription = true;
    }
}