package com.segular.entities.shipping;

import com.segular.entities.sales.Order;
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
@Table(name = "shipping_methods")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 50, nullable = false, unique = true)
    private String code;

    @Column(length = 255)
    private String description;

    @Column(name = "base_cost", precision = 15, scale = 2) // Renamed from baseCost to base_cost for consistency
    private BigDecimal baseCost;

    @Column(name = "estimated_days_min")
    private Integer estimatedDaysMin;

    @Column(name = "estimated_days_max")
    private Integer estimatedDaysMax;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "shipping_method_zones",
            joinColumns = @JoinColumn(name = "shipping_method_id"),
            inverseJoinColumns = @JoinColumn(name = "shipping_zone_id")
    )
    @Builder.Default
    private Set<ShippingZone> shippingZones = new HashSet<>();

    @OneToMany(mappedBy = "shippingMethod", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Order> orders = new HashSet<>();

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

    // FIXED: Add getCost() method
    public BigDecimal getCost() {
        return baseCost != null ? baseCost : BigDecimal.ZERO;
    }

    // Alternative method name for consistency
    public BigDecimal getBaseCost() {
        return getCost();
    }

    // Helper methods
    public void addShippingZone(ShippingZone shippingZone) {
        shippingZones.add(shippingZone);
        shippingZone.getShippingMethods().add(this);
    }

    public void removeShippingZone(ShippingZone shippingZone) {
        shippingZones.remove(shippingZone);
        shippingZone.getShippingMethods().remove(this);
    }

    public String getEstimatedDelivery() {
        if (estimatedDaysMin != null && estimatedDaysMax != null) {
            return estimatedDaysMin + "-" + estimatedDaysMax + " days";
        } else if (estimatedDaysMin != null) {
            return estimatedDaysMin + "+ days";
        }
        return "Not specified";
    }

    // Business logic methods
    public boolean isAvailableForZone(String zoneCode) {
        return shippingZones.stream()
                .anyMatch(zone -> zone.getCode().equals(zoneCode) && zone.isActive());
    }

    public boolean supportsInternational() {
        return shippingZones.stream()
                .anyMatch(zone -> zone.getCountries().size() > 1);
    }
}