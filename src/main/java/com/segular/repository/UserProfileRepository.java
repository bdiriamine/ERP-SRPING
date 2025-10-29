package com.segular.repository;

import com.segular.entities.core.User;
import com.segular.entities.core.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    // === MÉTHODES DE BASE POUR OneToOne ===

    // Trouver le profil d'un utilisateur
    Optional<UserProfile> findByUser(User user);

    // Trouver le profil par ID utilisateur
    Optional<UserProfile> findByUserId(Long userId);

    // Vérifier si un utilisateur a un profil
    boolean existsByUser(User user);
    boolean existsByUserId(Long userId);

    // Supprimer le profil d'un utilisateur
    void deleteByUser(User user);

    // Supprimer le profil par ID utilisateur
    @Modifying
    @Query("DELETE FROM UserProfile up WHERE up.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    // === MÉTHODES DE RECHERCHE ===

    // Trouver les profils par genre
    List<UserProfile> findByGender(UserProfile.Gender gender);

    // Trouver les profils par entreprise
    List<UserProfile> findByCompanyNameContainingIgnoreCase(String companyName);

    // Trouver les profils par poste
    List<UserProfile> findByJobTitleContainingIgnoreCase(String jobTitle);

    // Trouver les profils par date de naissance
    List<UserProfile> findByDateOfBirth(LocalDate dateOfBirth);

    // Trouver les profils nés après une certaine date
    List<UserProfile> findByDateOfBirthAfter(LocalDate date);

    // Trouver les profils nés avant une certaine date
    List<UserProfile> findByDateOfBirthBefore(LocalDate date);

    // Trouver les profils avec une URL de site web
    List<UserProfile> findByWebsiteUrlIsNotNull();

    // Trouver les profils avec une image de profil
    List<UserProfile> findByProfilePictureUrlIsNotNull();

    // === MÉTHODES DE MISE À JOUR ===

    // Mettre à jour l'image de profil
    @Modifying
    @Query("UPDATE UserProfile up SET up.profilePictureUrl = :profilePictureUrl WHERE up.user = :user")
    int updateProfilePicture(@Param("user") User user, @Param("profilePictureUrl") String profilePictureUrl);

    // Mettre à jour la biographie
    @Modifying
    @Query("UPDATE UserProfile up SET up.bio = :bio WHERE up.user = :user")
    int updateBio(@Param("user") User user, @Param("bio") String bio);

    // Compter le nombre de profils par genre
    @Query("SELECT up.gender, COUNT(up) FROM UserProfile up GROUP BY up.gender")
    List<Object[]> countByGender();

    // Recherche de profils par texte (bio, entreprise, poste)
    @Query("SELECT up FROM UserProfile up WHERE " +
            "(LOWER(up.bio) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(up.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(up.jobTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<UserProfile> searchProfiles(@Param("searchTerm") String searchTerm);

    // Trouver les profils avec préférences de langue spécifique
    @Query("SELECT up FROM UserProfile up WHERE up.preferences.language = :language")
    List<UserProfile> findByPreferencesLanguage(@Param("language") String language);

    // Mettre à jour la préférence de langue
    @Modifying
    @Query("UPDATE UserProfile up SET up.preferences.language = :language WHERE up.user = :user")
    int updateLanguagePreference(@Param("user") User user, @Param("language") String language);

    // Mettre à jour la préférence de fuseau horaire
    @Modifying
    @Query("UPDATE UserProfile up SET up.preferences.timezone = :timezone WHERE up.user = :user")
    int updateTimezonePreference(@Param("user") User user, @Param("timezone") String timezone);

    // Trouver les utilisateurs abonnés à la newsletter
    @Query("SELECT up FROM UserProfile up WHERE up.preferences.newsletterSubscription = true")
    List<UserProfile> findNewsletterSubscribers();

    // === MÉTHODES AJOUTÉES POUR PLUS DE FLEXIBILITÉ ===

    // Trouver les profils par plage de dates de naissance
    @Query("SELECT up FROM UserProfile up WHERE up.dateOfBirth BETWEEN :startDate AND :endDate")
    List<UserProfile> findByDateOfBirthBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Compter le nombre total de profils
    @Query("SELECT COUNT(up) FROM UserProfile up")
    long countAllProfiles();

    // Trouver les profils avec des préférences d'email activées
    @Query("SELECT up FROM UserProfile up WHERE up.preferences.emailNotifications = true")
    List<UserProfile> findByEmailNotificationsEnabled();

    // Trouver les profils par genre et entreprise
    List<UserProfile> findByGenderAndCompanyNameContainingIgnoreCase(UserProfile.Gender gender, String companyName);

    // Vérifier si un email de notification est activé pour un utilisateur
    @Query("SELECT up.preferences.emailNotifications FROM UserProfile up WHERE up.user.id = :userId")
    Optional<Boolean> findEmailNotificationStatusByUserId(@Param("userId") Long userId);

    // Trouver les profils avec notifications SMS activées
    @Query("SELECT up FROM UserProfile up WHERE up.preferences.smsNotifications = true")
    List<UserProfile> findBySmsNotificationsEnabled();
}