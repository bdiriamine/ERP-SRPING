package com.segular.repository;

import com.segular.entities.core.Country;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {

    // Basic queries
    Optional<Country> findByName(String name);
    Optional<Country> findByCode(String code);
    List<Country> findByActiveTrue();
    List<Country> findByCurrencyId(Long currencyId);

    // Existence checks
    boolean existsByName(String name);
    boolean existsByCode(String code);
    boolean existsByNameAndIdNot(String name, Long id);
    boolean existsByCodeAndIdNot(String code, Long id);

    // Search queries
    @Query("SELECT c FROM Country c WHERE c.active = :active AND c.name LIKE %:name%")
    List<Country> findByActiveAndNameContaining(@Param("active") boolean active, @Param("name") String name);

    @Query("SELECT c FROM Country c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(c.code) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Country> searchByNameOrCode(@Param("search") String search);

    // Eager loading queries
    @EntityGraph(attributePaths = {"currency"})
    Optional<Country> findWithCurrencyById(Long id);

    @EntityGraph(attributePaths = {"currency"})
    Optional<Country> findWithCurrencyByCode(String code);

    @EntityGraph(attributePaths = {"currency"})
    List<Country> findAllWithCurrencyBy();

    @EntityGraph(attributePaths = {"currency", "suppliers", "clients"})
    Optional<Country> findWithSuppliersAndClientsById(Long id);

    @EntityGraph(attributePaths = {"currency", "warehouses", "taxes"})
    Optional<Country> findWithWarehousesAndTaxesById(Long id);

    @EntityGraph(attributePaths = {"currency", "shippingZones"})
    Optional<Country> findWithShippingZonesById(Long id);

    @EntityGraph(attributePaths = {"currency", "suppliers", "clients", "warehouses", "taxes", "shippingZones"})
    Optional<Country> findWithDetailsById(Long id);

    // Advanced queries
    @Query("SELECT c FROM Country c WHERE c.phoneCode IS NOT NULL AND c.phoneCode != ''")
    List<Country> findCountriesWithPhoneCode();

    @Query("SELECT c FROM Country c WHERE SIZE(c.suppliers) > :minSuppliers")
    List<Country> findCountriesWithMinSuppliers(@Param("minSuppliers") int minSuppliers);

    @Query("SELECT c FROM Country c WHERE SIZE(c.clients) > :minClients")
    List<Country> findCountriesWithMinClients(@Param("minClients") int minClients);

    // Statistics
    @Query("SELECT COUNT(c) FROM Country c WHERE c.active = true")
    long countActiveCountries();

    @Query("SELECT c.currency.code, COUNT(c) FROM Country c GROUP BY c.currency.id, c.currency.code")
    List<Object[]> countCountriesByCurrency();

    @Query("SELECT COUNT(c) FROM Country c WHERE c.currency.id = :currencyId")
    long countByCurrencyId(@Param("currencyId") Long currencyId);
}