package com.segular.entities.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import com.segular.entities.sales.OrderItem;
import com.segular.entities.core.Tax;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "products")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 100, nullable = false, unique = true)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id")
    private Unit unit;

    @Column(name = "purchase_price", precision = 15, scale = 2)
    private BigDecimal purchasePrice;

    @Column(name = "sale_price", precision = 15, scale = 2)
    private BigDecimal salePrice;

    @Column(name = "current_stock", precision = 15, scale = 3)
    @Builder.Default
    private BigDecimal currentStock = BigDecimal.ZERO;

    @Column(name = "min_stock", precision = 15, scale = 3)
    @Builder.Default
    private BigDecimal minStock = BigDecimal.ZERO;

    @Column(name = "max_stock", precision = 15, scale = 3)
    @Builder.Default
    private BigDecimal maxStock = BigDecimal.ZERO;

    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Missing relationships from your original entity
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "product_taxes",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "tax_id")
    )
    @Builder.Default
    private Set<Tax> taxes = new HashSet<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<OrderItem> orderItems = new HashSet<>();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Business logic methods
    public boolean isOutOfStock() {
        return currentStock.compareTo(BigDecimal.ZERO) <= 0;
    }

    public boolean needsRestocking() {
        return minStock != null && currentStock.compareTo(minStock) <= 0;
    }

    public boolean isOverstocked() {
        return maxStock != null && currentStock.compareTo(maxStock) > 0;
    }

    public BigDecimal calculateTaxAmount() {
        if (taxes == null || salePrice == null) {
            return BigDecimal.ZERO;
        }

        return taxes.stream()
                .map(tax -> salePrice.multiply(tax.getTaxRate().divide(BigDecimal.valueOf(100))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getPriceWithTax() {
        if (salePrice == null) {
            return null;
        }
        return salePrice.add(calculateTaxAmount());
    }

    public void addStock(BigDecimal quantity) {
        if (quantity != null && quantity.compareTo(BigDecimal.ZERO) > 0) {
            this.currentStock = this.currentStock.add(quantity);
        }
    }

    public void removeStock(BigDecimal quantity) {
        if (quantity != null && quantity.compareTo(BigDecimal.ZERO) > 0) {
            if (this.currentStock.compareTo(quantity) >= 0) {
                this.currentStock = this.currentStock.subtract(quantity);
            } else {
                throw new IllegalArgumentException("Insufficient stock. Available: " +
                        this.currentStock + ", requested: " + quantity);
            }
        }
    }

    // Utility methods for tax management
    public void addTax(Tax tax) {
        if (taxes == null) {
            taxes = new HashSet<>();
        }
        taxes.add(tax);
    }

    public void removeTax(Tax tax) {
        if (taxes != null) {
            taxes.remove(tax);
        }
    }

    // Validation method
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
                code != null && !code.trim().isEmpty() &&
                category != null &&
                unit != null;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", active=" + active +
                ", currentStock=" + currentStock +
                '}';
    }
}