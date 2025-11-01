package com.segular.entities.inventory;

import com.segular.entities.sales.OrderItem;
import com.segular.entities.sales.InvoiceItem;
import com.segular.entities.core.Tax;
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
@Table(name = "products")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Changed from long to Long

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 100, nullable = false, unique = true)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Relationships from ERD
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id")
    private Unit unit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_id")
    private Tax tax;

    // Pricing fields
    @Column(name = "purchase_price", precision = 15, scale = 2)
    private BigDecimal purchasePrice;

    @Column(name = "sale_price", precision = 15, scale = 2)
    private BigDecimal salePrice;

    // Stock management fields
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

    // Relationships from ERD
    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<OrderItem> orderItems = new HashSet<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Stock> stocks = new HashSet<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<InvoiceItem> invoiceItems = new HashSet<>();

    // Additional tax relationship (many-to-many for multiple taxes)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "product_taxes",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "tax_id")
    )
    @Builder.Default
    private Set<Tax> taxes = new HashSet<>();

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

    // Utility methods for relationship management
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

    public void addOrderItem(OrderItem orderItem) {
        if (orderItems == null) {
            orderItems = new HashSet<>();
        }
        orderItems.add(orderItem);
        orderItem.setProduct(this);
    }

    public void removeOrderItem(OrderItem orderItem) {
        if (orderItems != null) {
            orderItems.remove(orderItem);
            orderItem.setProduct(null);
        }
    }

    public void addInvoiceItem(InvoiceItem invoiceItem) {
        if (invoiceItems == null) {
            invoiceItems = new HashSet<>();
        }
        invoiceItems.add(invoiceItem);
        invoiceItem.setProduct(this);
    }

    public void removeInvoiceItem(InvoiceItem invoiceItem) {
        if (invoiceItems != null) {
            invoiceItems.remove(invoiceItem);
            invoiceItem.setProduct(null);
        }
    }

    public void addStock(Stock stock) {
        if (stocks == null) {
            stocks = new HashSet<>();
        }
        stocks.add(stock);
        stock.setProduct(this);
    }

    public void removeStock(Stock stock) {
        if (stocks != null) {
            stocks.remove(stock);
            stock.setProduct(null);
        }
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
        if (supplier != null && !supplier.getProducts().contains(this)) {
            supplier.getProducts().add(this);
        }
    }

    public void setCategory(Category category) {
        this.category = category;
        if (category != null && !category.getProducts().contains(this)) {
            category.getProducts().add(this);
        }
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
        if (unit != null && !unit.getProducts().contains(this)) {
            unit.getProducts().add(this);
        }
    }

    // Validation method
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
                code != null && !code.trim().isEmpty() &&
                category != null &&
                unit != null;
    }

    // Additional business methods
    public BigDecimal getProfitMargin() {
        if (purchasePrice == null || salePrice == null) {
            return BigDecimal.ZERO;
        }
        return salePrice.subtract(purchasePrice);
    }

    public BigDecimal getProfitMarginPercentage() {
        if (purchasePrice == null || salePrice == null || purchasePrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return getProfitMargin()
                .divide(purchasePrice, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    public BigDecimal getTotalStockValue() {
        if (purchasePrice == null || currentStock == null) {
            return BigDecimal.ZERO;
        }
        return purchasePrice.multiply(currentStock);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product product = (Product) o;
        return id != null && id.equals(product.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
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