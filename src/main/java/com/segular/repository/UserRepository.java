package com.segular.repository;

import java.util.List;
import java.util.Optional;

import com.segular.entities.core.User;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface UserRepository extends JpaRepository<User, Long>  {

    // Méthode basique - utilisez celle-ci d'abord
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    // Méthode avec jointure - si vous voulez charger les rôles
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = :username")
    Optional<User> findByUsernameWithRoles(@Param("username") String username);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.email = :email")
    Optional<User> findByEmailWithRoles(@Param("email") String email);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    // New methods for update validation
    boolean existsByEmailAndIdNot(String email, Long id);
    boolean existsByUsernameAndIdNot(String username, Long id);

    // Method to find users by enabled status
    List<User> findByEnabled(boolean enabled);

    // Method to find users by role
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);

    // Method to check if user exists and is enabled
    boolean existsByIdAndEnabled(Long id, boolean enabled);

    // Method to find users with roles (eager loading)
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles")
    List<User> findAllWithRoles();

    // Dans UserRepository.java
    @Query("SELECT u FROM User u " +
            "LEFT JOIN FETCH u.roles " +
            "LEFT JOIN FETCH u.profile " +
            "LEFT JOIN FETCH u.addresses " +
            "WHERE u.username = :username")
    Optional<User> findByUsernameWithRolesAndProfileAndAddresses(@Param("username") String username);

    @Query("SELECT u FROM User u " +
            "LEFT JOIN FETCH u.roles " +
            "LEFT JOIN FETCH u.profile " +
            "LEFT JOIN FETCH u.addresses " +
            "WHERE u.email = :email")
    Optional<User> findByEmailWithRolesAndProfileAndAddresses(@Param("email") String email);

    // Dans UserRepository
    @Query("SELECT u FROM User u " +
            "LEFT JOIN FETCH u.roles " +
            "LEFT JOIN FETCH u.profile " +
            "LEFT JOIN FETCH u.addresses " +
            "WHERE u.id = :id")
    Optional<User> findByIdWithAllRelations(@Param("id") Long id);
}
