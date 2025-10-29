package com.segular.entities.core;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import com.segular.entities.inventory.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "taxes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tax {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "tax_rate", precision = 5, scale = 2, nullable = false)
    private BigDecimal taxRate; // 20.00 pour 20%

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "is_compound")
    @Builder.Default
    private Boolean isCompound = false; // Pour les taxes composées

    @Enumerated(EnumType.STRING)
    @Column(name = "tax_type", length = 30)
    @Builder.Default
    private TaxType type = TaxType.VAT; // TVA, Sales Tax, etc.

    @Builder.Default
    private Boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_id")
    private Country country;

    // Relations manquantes
    @ManyToMany(mappedBy = "taxes", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Product> products = new HashSet<>();

    // Timestamps
    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Callbacks
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Enum pour le type de taxe
    public enum TaxType {
        VAT,            // TVA
        SALES_TAX,      // Taxe sur les ventes
        IMPORT_TAX,     // Taxe d'importation
        EXCISE_TAX,     // Taxe d'accise
        ENVIRONMENTAL_TAX, // Taxe environnementale
        OTHER           // Autre
    }

    // === BUSINESS LOGIC METHODS ===

    /**
     * Convertit le taux de taxe en décimal (ex: 20% → 0.20)
     */
    public BigDecimal getRateAsDecimal() {
        return taxRate != null ?
                taxRate.divide(BigDecimal.valueOf(100), 4, BigDecimal.ROUND_HALF_UP) :
                BigDecimal.ZERO;
    }

    /**
     * Calcule le montant de la taxe pour un montant donné
     */
    public BigDecimal calculateTaxAmount(BigDecimal amount) {
        if (amount == null || taxRate == null) {
            return BigDecimal.ZERO;
        }
        return amount.multiply(getRateAsDecimal())
                .setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Calcule le montant TTC à partir du montant HT
     */
    public BigDecimal calculateAmountWithTax(BigDecimal amountWithoutTax) {
        if (amountWithoutTax == null) {
            return null;
        }
        return amountWithoutTax.add(calculateTaxAmount(amountWithoutTax));
    }

    /**
     * Extrait le montant HT à partir du montant TTC
     */
    public BigDecimal calculateAmountWithoutTax(BigDecimal amountWithTax) {
        if (amountWithTax == null || taxRate == null || taxRate.compareTo(BigDecimal.ZERO) == 0) {
            return amountWithTax;
        }
        BigDecimal rate = getRateAsDecimal().add(BigDecimal.ONE);
        return amountWithTax.divide(rate, 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Vérifie si la taxe est utilisée par des produits
     */
    public boolean isUsed() {
        return products != null && !products.isEmpty();
    }

    /**
     * Vérifie la validité de la taxe
     */
    public boolean isValid() {
        return code != null && !code.trim().isEmpty() &&
                name != null && !name.trim().isEmpty() &&
                taxRate != null && taxRate.compareTo(BigDecimal.ZERO) >= 0;
    }

    /**
     * Vérifie si la taxe est applicable pour un pays donné
     */
    public boolean isApplicableForCountry(Country country) {
        if (country == null) return true; // Taxe globale
        return this.country == null || this.country.equals(country);
    }

    // === UTILITY METHODS ===

    public void addProduct(Product product) {
        if (products == null) {
            products = new HashSet<>();
        }
        products.add(product);
    }

    public void removeProduct(Product product) {
        if (products != null) {
            products.remove(product);
        }
    }

    // === TO STRING ===

    @Override
    public String toString() {
        return "Tax{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", taxRate=" + taxRate +
                ", type=" + type +
                ", active=" + active +
                '}';
    }

    // === BUILDER CUSTOMIZATION ===

    // Custom builder pour gérer les valeurs par défaut
    public static class TaxBuilder {
        private Boolean active = true;
        private Boolean isDefault = false;
        private Boolean isCompound = false;
        private TaxType type = TaxType.VAT;
        private LocalDateTime createdAt = LocalDateTime.now();
        private LocalDateTime updatedAt = LocalDateTime.now();
    }
}