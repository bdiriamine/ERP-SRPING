package com.segular.repository;

import com.segular.entities.core.Currency;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CurrencyRepository extends JpaRepository<Currency, Long> {

    // Find currency by code (exact match)
    Optional<Currency> findByCode(String code);

    // Find currency by name (exact match)
    Optional<Currency> findByName(String name);

    // Find the base currency
    Optional<Currency> findByBaseCurrencyTrue();

    // Find all active currencies
    List<Currency> findByActiveTrue();

    // Find all inactive currencies
    List<Currency> findByActiveFalse();

    @EntityGraph(attributePaths = {"countries"})
    Optional<Currency> findWithCountriesById(Long id);

    @EntityGraph(attributePaths = {"countries"})
    Optional<Currency> findWithCountriesByCode(String code);

    @EntityGraph(attributePaths = {"countries"})
    List<Currency> findAllWithCountriesBy();

    @EntityGraph(attributePaths = {"countries"})
    Optional<Currency> findWithCountriesByBaseCurrencyTrue();

    @EntityGraph(attributePaths = {"countries"})
    List<Currency> findWithCountriesByActiveTrue();

    // Count countries for a currency
    @Query("SELECT COUNT(c) FROM Country c WHERE c.currency.id = :currencyId")
    long countCountriesByCurrencyId(@Param("currencyId") Long currencyId);

    // Find currencies with country count
    @Query("SELECT curr, COUNT(country) FROM Currency curr LEFT JOIN curr.countries country GROUP BY curr.id")
    List<Object[]> findAllWithCountryCount();

    // Find currencies used by specific number of countries
    @Query("SELECT curr FROM Currency curr WHERE (SELECT COUNT(c) FROM Country c WHERE c.currency = curr) >= :minCountries")
    List<Currency> findByMinCountryUsage(@Param("minCountries") long minCountries);

    // Find currencies by active status
    List<Currency> findByActive(boolean active);

    // Check if currency with code exists
    boolean existsByCode(String code);

    // Check if currency with name exists
    boolean existsByName(String name);

    // Check if currency with symbol exists
    boolean existsBySymbol(String symbol);

    // Check if another currency with same code exists (excluding specific ID)
    boolean existsByCodeAndIdNot(String code, Long id);

    // Check if another currency with same name exists (excluding specific ID)
    boolean existsByNameAndIdNot(String name, Long id);

    // Check if another currency with same symbol exists (excluding specific ID)
    boolean existsBySymbolAndIdNot(String symbol, Long id);

    // Search currencies by code or name (case-insensitive)
    @Query("SELECT c FROM Currency c WHERE LOWER(c.code) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Currency> searchByCodeOrName(@Param("searchTerm") String searchTerm);

    // Search active currencies by code or name (case-insensitive)
    @Query("SELECT c FROM Currency c WHERE c.active = true AND (LOWER(c.code) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Currency> searchActiveCurrencies(@Param("searchTerm") String searchTerm);

    // Find active currencies excluding a specific currency
    @Query("SELECT c FROM Currency c WHERE c.active = true AND c.id != :excludeId")
    List<Currency> findActiveCurrenciesExcludingId(@Param("excludeId") Long excludeId);

    // Find currencies with exchange rate greater than specified value
    List<Currency> findByExchangeRateGreaterThan(Double exchangeRate);

    // Find currencies with exchange rate less than specified value
    List<Currency> findByExchangeRateLessThan(Double exchangeRate);

    // Find currencies by exchange rate range
    @Query("SELECT c FROM Currency c WHERE c.exchangeRate BETWEEN :minRate AND :maxRate")
    List<Currency> findByExchangeRateBetween(@Param("minRate") Double minRate, @Param("maxRate") Double maxRate);

    // Count total number of currencies
    long count();

    // Count active currencies
    long countByActiveTrue();

    // Count inactive currencies
    long countByActiveFalse();

    // Count base currencies (should typically be 0 or 1)
    long countByBaseCurrencyTrue();

    // Find currencies ordered by name ascending
    List<Currency> findByOrderByNameAsc();

    // Find currencies ordered by name descending
    List<Currency> findByOrderByNameDesc();

    // Find active currencies ordered by name ascending
    List<Currency> findByActiveTrueOrderByNameAsc();

    // Find currencies by code in list (bulk search)
    List<Currency> findByCodeIn(List<String> codes);

    // Find currencies that are not base currency
    List<Currency> findByBaseCurrencyFalse();

    // Find active currencies that are not base currency
    List<Currency> findByActiveTrueAndBaseCurrencyFalse();

    // Check if any currency is set as base (useful for validation)
    @Query("SELECT COUNT(c) > 0 FROM Currency c WHERE c.baseCurrency = true")
    boolean existsBaseCurrency();

    // Check if specific currency is the base currency
    @Query("SELECT c.baseCurrency FROM Currency c WHERE c.id = :id")
    Optional<Boolean> isBaseCurrency(@Param("id") Long id);

    // Find currencies with null exchange rate
    List<Currency> findByExchangeRateIsNull();

    // Find currencies with not null exchange rate
    List<Currency> findByExchangeRateIsNotNull();

    // Find currencies by name containing (case-insensitive)
    List<Currency> findByNameContainingIgnoreCase(String name);

    // Find currencies by code containing (case-insensitive)
    List<Currency> findByCodeContainingIgnoreCase(String code);
}