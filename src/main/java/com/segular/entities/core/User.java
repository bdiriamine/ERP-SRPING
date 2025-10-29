package com.segular.entities.core;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import com.segular.entities.sales.Order;
import com.segular.entities.sales.PaymentMethod;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Builder.Default
    private boolean enabled = true;

    @Column(name = "first_name", length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    @Column(length = 20)
    private String phone;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Column(name="created_at", updatable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name="updated_at")
    private LocalDateTime updateAt = LocalDateTime.now();

    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name="user_Roles",
            joinColumns = @JoinColumn(name="user_id"),
            inverseJoinColumns = @JoinColumn(name="role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    // CHANGEMENT : OneToOne au lieu de OneToMany
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private UserProfile profile; // Singulier au lieu de pluriel

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Address> addresses = new HashSet<>();

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Order> orders = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<PaymentMethod> paymentMethods = new HashSet<>();

    // Méthodes pour gérer l'adresse
    public void addAddress(Address address) {
        addresses.add(address);
        address.setUser(this);
    }

    public void removeAddress(Address address) {
        addresses.remove(address);
        address.setUser(null);
    }

    public Address getPrimaryAddress() {
        return addresses.stream()
                .filter(Address::isPrimary)
                .findFirst()
                .orElse(null);
    }

    public Address getShippingAddress() {
        return addresses.stream()
                .filter(Address::isShippingAddress)
                .findFirst()
                .orElse(getPrimaryAddress());
    }

    public Address getBillingAddress() {
        return addresses.stream()
                .filter(Address::isBillingAddress)
                .findFirst()
                .orElse(getPrimaryAddress());
    }

    // CHANGEMENT : Méthodes pour gérer le profil (un seul)
    public void setProfile(UserProfile profile) {
        this.profile = profile;
        if (profile != null) {
            profile.setUser(this);
        }
    }

    public void removeProfile() {
        if (this.profile != null) {
            this.profile.setUser(null);
            this.profile = null;
        }
    }

    // CHANGEMENT : Plus besoin de getMainProfile(), on a directement getProfile()
    public UserProfile getProfile() {
        return this.profile;
    }

    // Méthodes utilitaires
    public void recordLogin() {
        this.lastLogin = LocalDateTime.now();
        this.updateAt = LocalDateTime.now();
    }

    public String getFullName() {
        return (firstName != null ? firstName + " " : "") +
                (lastName != null ? lastName : "");
    }

    @PreUpdate
    protected void onUpdate() {
        updateAt = LocalDateTime.now();
    }
}