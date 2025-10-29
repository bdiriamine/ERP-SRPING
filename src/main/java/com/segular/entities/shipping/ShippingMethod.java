package com.segular.entities.shipping;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.segular.entities.sales.Order;
import lombok.*;
import jakarta.persistence.*;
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
@EqualsAndHashCode(of = "id")
public class ShippingMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "estimated_days")
    private Integer estimatedDays;

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal cost = BigDecimal.ZERO;

    @Builder.Default
    private Boolean active = true;


    @OneToMany(mappedBy = "shippingMethod", fetch = FetchType.LAZY)
    @Builder.Default
    @JsonIgnore
    private Set<Order> orders = new HashSet<>();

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
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }


    public boolean isAvailable() {
        return Boolean.TRUE.equals(active);
    }

    public BigDecimal calculateShippingCost(int quantity) {
        return cost.multiply(BigDecimal.valueOf(quantity));
    }


    public ShippingMethod(String code, String name, BigDecimal cost) {
        this.code = code;
        this.name = name;
        this.cost = cost;
    }


    public ShippingMethod(String code, String name, String description, BigDecimal cost, Integer estimatedDays) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.cost = cost;
        this.estimatedDays = estimatedDays;
    }

    @Override
    public String toString() {
        return "ShippingMethod{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", cost=" + cost +
                ", estimatedDays=" + estimatedDays +
                ", active=" + active +
                '}';
    }
}