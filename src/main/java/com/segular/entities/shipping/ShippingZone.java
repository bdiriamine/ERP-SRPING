package com.segular.entities.shipping;

import com.segular.entities.core.Country;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "shipping_zones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingZone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 10, nullable = false, unique = true)
    private String code;

    @Column(precision = 15, scale = 2)
    private BigDecimal baseRate;

    @ManyToMany(mappedBy = "shippingZones", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Country> countries = new HashSet<>();

    // FIXED: Updated mapping - now mappedBy "shippingZones" which exists in ShippingMethod
    @ManyToMany(mappedBy = "shippingZones", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<ShippingMethod> shippingMethods = new HashSet<>();

    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper methods
    public void addCountry(Country country) {
        countries.add(country);
        country.getShippingZones().add(this);
    }

    public void removeCountry(Country country) {
        countries.remove(country);
        country.getShippingZones().remove(this);
    }

    public void addShippingMethod(ShippingMethod shippingMethod) {
        shippingMethods.add(shippingMethod);
        shippingMethod.getShippingZones().add(this);
    }

    public void removeShippingMethod(ShippingMethod shippingMethod) {
        shippingMethods.remove(shippingMethod);
        shippingMethod.getShippingZones().remove(this);
    }
}