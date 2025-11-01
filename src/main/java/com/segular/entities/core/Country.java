package com.segular.entities.core;

import com.segular.entities.sales.Client;
import com.segular.entities.inventory.Supplier;
import com.segular.entities.inventory.Warehouse;
import com.segular.entities.shipping.ShippingZone;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "countries")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Changed from long to Long

    @Column(length = 50, nullable = false, unique = true)
    private String name;

    @Column(unique = true, nullable = false, length = 3)
    private String code;

    @Builder.Default
    private boolean active = true;

    @Column(length = 10)
    private String phoneCode;

    // EXISTING: Currency relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id")
    private Currency currency;

    // EXISTING: Suppliers relationship
    @OneToMany(mappedBy = "country", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Supplier> suppliers = new HashSet<>();

    // EXISTING: Clients relationship
    @OneToMany(mappedBy = "country", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Client> clients = new HashSet<>();

    // MISSING: ShippingZones relationship (ManyToMany)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "country_shipping_zones",
            joinColumns = @JoinColumn(name = "country_id"),
            inverseJoinColumns = @JoinColumn(name = "shipping_zone_id")
    )
    @Builder.Default
    private Set<ShippingZone> shippingZones = new HashSet<>();

    // MISSING: Taxes relationship
    @OneToMany(mappedBy = "country", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Tax> taxes = new HashSet<>();

    // MISSING: Warehouses relationship
    @OneToMany(mappedBy = "country", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Warehouse> warehouses = new HashSet<>();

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

    // Helper methods for bidirectional relationships
    public void addShippingZone(ShippingZone shippingZone) {
        shippingZones.add(shippingZone);
        shippingZone.getCountries().add(this);
    }

    public void removeShippingZone(ShippingZone shippingZone) {
        shippingZones.remove(shippingZone);
        shippingZone.getCountries().remove(this);
    }

    public void addTax(Tax tax) {
        taxes.add(tax);
        tax.setCountry(this);
    }

    public void removeTax(Tax tax) {
        taxes.remove(tax);
        tax.setCountry(null);
    }

    public void addWarehouse(Warehouse warehouse) {
        warehouses.add(warehouse);
        warehouse.setCountry(this);
    }

    public void removeWarehouse(Warehouse warehouse) {
        warehouses.remove(warehouse);
        warehouse.setCountry(null);
    }

    public void addSupplier(Supplier supplier) {
        suppliers.add(supplier);
        supplier.setCountry(this);
    }

    public void removeSupplier(Supplier supplier) {
        suppliers.remove(supplier);
        supplier.setCountry(null);
    }

    public void addClient(Client client) {
        clients.add(client);
        client.setCountry(this);
    }

    public void removeClient(Client client) {
        clients.remove(client);
        client.setCountry(null);
    }

    // Utility methods
    public boolean hasCurrency() {
        return currency != null;
    }

    public int getTotalSuppliers() {
        return suppliers != null ? suppliers.size() : 0;
    }

    public int getTotalClients() {
        return clients != null ? clients.size() : 0;
    }

    public int getTotalWarehouses() {
        return warehouses != null ? warehouses.size() : 0;
    }

    public int getTotalTaxes() {
        return taxes != null ? taxes.size() : 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Country)) return false;
        Country country = (Country) o;
        return id != null && id.equals(country.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Country{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", code='" + code + '\'' +
                ", active=" + active +
                ", phoneCode='" + phoneCode + '\'' +
                '}';
    }
}