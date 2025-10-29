package com.segular.entities.core;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "street", nullable = false, length = 255) // ✅ Changé de "streetAddress" à "street"
    private String street;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(name = "state", length = 100) // ✅ Changé de "stateProvince" à "state"
    private String state;

    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;

    @Column(nullable = false, length = 100) // ✅ Ajout de nullable = false
    private String country;

    @Column(name = "is_primary")
    @Builder.Default
    private boolean primary = false;

    @Column(name = "is_shipping_address") // ✅ Ajout du champ manquant
    @Builder.Default
    private boolean shippingAddress = false;

    @Column(name = "is_billing_address") // ✅ Ajout du champ manquant
    @Builder.Default
    private boolean billingAddress = false;

    @Column(name = "address_type", length = 20)
    @Builder.Default
    private String addressType = "HOME"; // HOME, WORK, BILLING, SHIPPING

    @Column(length = 50)
    private String label; // "Maison", "Bureau", etc.

    // Relation avec User
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Méthodes utilitaires
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();
        sb.append(street);

        if (city != null && !city.isEmpty()) {
            sb.append(", ").append(city);
        }

        if (state != null && !state.isEmpty()) {
            sb.append(", ").append(state);
        }

        if (postalCode != null && !postalCode.isEmpty()) {
            sb.append(" ").append(postalCode);
        }

        if (country != null && !country.isEmpty()) {
            sb.append(", ").append(country);
        }

        return sb.toString();
    }

    // ✅ Mise à jour des méthodes utilitaires
    public boolean isShippingAddress() {
        return shippingAddress || "SHIPPING".equals(addressType) || primary;
    }

    public boolean isBillingAddress() {
        return billingAddress || "BILLING".equals(addressType) || primary;
    }

    @Override
    public String toString() {
        return "Address{" +
                "id=" + id +
                ", street='" + street + '\'' +
                ", city='" + city + '\'' +
                ", state='" + state + '\'' +
                ", postalCode='" + postalCode + '\'' +
                ", country='" + country + '\'' +
                ", primary=" + primary +
                ", shippingAddress=" + shippingAddress +
                ", billingAddress=" + billingAddress +
                ", addressType='" + addressType + '\'' +
                '}';
    }
}