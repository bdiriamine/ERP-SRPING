package com.segular.service;

import com.segular.Mappers.CurrencyMapper;
import com.segular.dto.CreateCurrencyRequest;
import com.segular.dto.CurrencyDTO;
import com.segular.dto.UpdateCurrencyRequest;

import com.segular.entities.core.Currency;

import com.segular.repository.CurrencyRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyService {

    private final CurrencyRepository currencyRepository;
    private final CurrencyMapper currencyMapper;

    @Transactional(readOnly = true)
    public List<CurrencyDTO> getAllCurrencies() {
        log.info("Fetching all currencies");
        return currencyRepository.findByOrderByNameAsc()
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<CurrencyDTO> getActiveCurrencies() {
        log.info("Fetching all active currencies");
        return currencyRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<CurrencyDTO> getInactiveCurrencies() {
        log.info("Fetching all inactive currencies");
        return currencyRepository.findByActiveFalse()
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public CurrencyDTO getCurrencyById(Long id) {
        log.info("Fetching currency with id: {}", id);
        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devise non trouvée avec l'ID: " + id));
        return currencyMapper.toDTO(currency);
    }
    @Transactional(readOnly = true)
    public CurrencyDTO getCurrencyByCode(String code) {
        log.info("Fetching currency with code: {}", code);
        Currency currency = currencyRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Devise non trouvée avec le code: " + code));
        return currencyMapper.toDTO(currency);
    }
    @Transactional(readOnly = true)
    public CurrencyDTO getBaseCurrency() {
        log.info("Fetching base currency");
        Currency currency = currencyRepository.findByBaseCurrencyTrue()
                .orElseThrow(() -> new RuntimeException("Aucune devise de base définie"));
        return currencyMapper.toDTO(currency);
    }
    @Transactional(readOnly = true)
    public List<CurrencyDTO> searchCurrencies(String searchTerm) {
        log.info("Searching currencies with term: {}", searchTerm);
        return currencyRepository.searchByCodeOrName(searchTerm)
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<CurrencyDTO> searchActiveCurrencies(String searchTerm) {
        log.info("Searching active currencies with term: {}", searchTerm);
        return currencyRepository.searchActiveCurrencies(searchTerm)
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<CurrencyDTO> getCurrenciesByExchangeRateRange(Double minRate, Double maxRate) {
        log.info("Fetching currencies with exchange rate between {} and {}", minRate, maxRate);
        return currencyRepository.findByExchangeRateBetween(minRate, maxRate)
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<CurrencyDTO> getCurrenciesWithHighExchangeRate(Double threshold) {
        log.info("Fetching currencies with exchange rate greater than {}", threshold);
        return currencyRepository.findByExchangeRateGreaterThan(threshold)
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<CurrencyDTO> getCurrenciesWithLowExchangeRate(Double threshold) {
        log.info("Fetching currencies with exchange rate less than {}", threshold);
        return currencyRepository.findByExchangeRateLessThan(threshold)
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }
    @Transactional
    public CurrencyDTO createCurrency(CreateCurrencyRequest request) {
        log.info("Creating new currency: {}", request.getName());

        // Validate unique code
        if (currencyRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Une devise avec le code '" + request.getCode() + "' existe déjà");
        }

        // Validate unique name
        if (currencyRepository.existsByName(request.getName())) {
            throw new RuntimeException("Une devise avec le nom '" + request.getName() + "' existe déjà");
        }

        // Handle base currency logic
        if (Boolean.TRUE.equals(request.getIsBaseCurrency())) {
            currencyRepository.findByBaseCurrencyTrue().ifPresent(existingBase -> {
                existingBase.setBaseCurrency(false);
                currencyRepository.save(existingBase);
                log.info("Previous base currency {} unset", existingBase.getCode());
            });
        }

        Currency currency = currencyMapper.toEntity(request);
        Currency savedCurrency = currencyRepository.save(currency);
        log.info("Currency created successfully with id: {}", savedCurrency.getId());
        return currencyMapper.toDTO(savedCurrency);
    }
    @Transactional
    public CurrencyDTO updateCurrency(Long id, UpdateCurrencyRequest request) {
        log.info("Updating currency with id: {}", id);

        Currency existingCurrency = currencyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devise non trouvée avec l'ID: " + id));

        // Validate unique name if provided and changed
        if (request.getName() != null &&
                !request.getName().equals(existingCurrency.getName()) &&
                currencyRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new RuntimeException("Une devise avec le nom '" + request.getName() + "' existe déjà");
        }

        // Validate unique symbol if provided and changed
        if (request.getSymbol() != null &&
                !request.getSymbol().equals(existingCurrency.getSymbol()) &&
                currencyRepository.existsBySymbolAndIdNot(request.getSymbol(), id)) {
            throw new RuntimeException("Une devise avec le symbole '" + request.getSymbol() + "' existe déjà");
        }

        // Handle base currency logic
        if (Boolean.TRUE.equals(request.getIsBaseCurrency()) && !existingCurrency.isBaseCurrency()) {
            currencyRepository.findByBaseCurrencyTrue().ifPresent(currentBase -> {
                if (!currentBase.getId().equals(id)) {
                    currentBase.setBaseCurrency(false);
                    currencyRepository.save(currentBase);
                    log.info("Previous base currency {} unset", currentBase.getCode());
                }
            });
        }

        // Update fields
        if (request.getName() != null) {
            existingCurrency.setName(request.getName());
        }
        if (request.getSymbol() != null) {
            existingCurrency.setSymbol(request.getSymbol());
        }
        if (request.getExchangeRate() != null) {
            existingCurrency.setExchangeRate(request.getExchangeRate());
        }
        if (request.getIsBaseCurrency() != null) {
            existingCurrency.setBaseCurrency(request.getIsBaseCurrency());
        }
        if (request.getActive() != null) {
            // Prevent deactivating base currency
            if (existingCurrency.isBaseCurrency() && !request.getActive()) {
                throw new RuntimeException("Impossible de désactiver la devise de base");
            }
            existingCurrency.setActive(request.getActive());
        }

        Currency updatedCurrency = currencyRepository.save(existingCurrency);
        log.info("Currency updated successfully with id: {}", id);
        return currencyMapper.toDTO(updatedCurrency);
    }

    @Transactional(readOnly = true)
    public CurrencyDTO getCurrencyWithCountries(Long id) {
        log.info("Fetching currency with countries for id: {}", id);
        Currency currency = currencyRepository.findWithCountriesById(id)
                .orElseThrow(() -> new RuntimeException("Devise non trouvée avec l'ID: " + id));
        return currencyMapper.toDTO(currency);
    }

    @Transactional(readOnly = true)
    public CurrencyDTO getCurrencyByCodeWithCountries(String code) {
        log.info("Fetching currency with countries for code: {}", code);
        Currency currency = currencyRepository.findWithCountriesByCode(code)
                .orElseThrow(() -> new RuntimeException("Devise non trouvée avec le code: " + code));
        return currencyMapper.toDTO(currency);
    }

    @Transactional(readOnly = true)
    public List<CurrencyDTO> getAllCurrenciesWithCountries() {
        log.info("Fetching all currencies with countries");
        return currencyRepository.findAllWithCountriesBy()
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CurrencyDTO getBaseCurrencyWithCountries() {
        log.info("Fetching base currency with countries");
        Currency currency = currencyRepository.findWithCountriesByBaseCurrencyTrue()
                .orElseThrow(() -> new RuntimeException("Aucune devise de base définie"));
        return currencyMapper.toDTO(currency);
    }

    @Transactional(readOnly = true)
    public List<CurrencyDTO> getActiveCurrenciesWithCountries() {
        log.info("Fetching active currencies with countries");
        return currencyRepository.findWithCountriesByActiveTrue()
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long getCountryCountForCurrency(Long currencyId) {
        log.info("Counting countries for currency id: {}", currencyId);
        return currencyRepository.countCountriesByCurrencyId(currencyId);
    }

    @Transactional(readOnly = true)
    public List<CurrencyDTO> getCurrenciesWithMinCountryUsage(long minCountries) {
        log.info("Fetching currencies used by at least {} countries", minCountries);
        return currencyRepository.findByMinCountryUsage(minCountries)
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CurrencyStatsDTO getCurrencyStatsWithCountries() {
        log.info("Fetching currency statistics with country data");

        long totalCurrencies = currencyRepository.count();
        long activeCurrencies = currencyRepository.countByActiveTrue();
        long baseCurrencyCount = currencyRepository.countByBaseCurrencyTrue();
        boolean hasBaseCurrency = currencyRepository.existsBaseCurrency();

        // Get currency usage statistics
        List<Object[]> usageStats = currencyRepository.findAllWithCountryCount();

        return CurrencyStatsDTO.builder()
                .totalCurrencies(totalCurrencies)
                .activeCurrencies(activeCurrencies)
                .inactiveCurrencies(totalCurrencies - activeCurrencies)
                .baseCurrencyCount(baseCurrencyCount)
                .hasBaseCurrency(hasBaseCurrency)
                .currencyUsage(usageStats)
                .build();
    }
    @Transactional
    public void deleteCurrency(Long id) {
        log.info("Deleting currency with id: {}", id);
        Currency currency = currencyRepository.findWithCountriesById(id)
                .orElseThrow(() -> new RuntimeException("Devise non trouvée avec l'ID: " + id));

        if (currency.isBaseCurrency()) {
            throw new RuntimeException("Impossible de supprimer la devise de base");
        }

        if (!currency.getCountries().isEmpty()) {
            throw new RuntimeException("Impossible de supprimer la devise. Elle est utilisée par " +
                    currency.getCountries().size() + " pays");
        }

        currencyRepository.delete(currency);
        log.info("Currency deleted successfully with id: {}", id);
    }

    @Transactional
    public CurrencyDTO toggleCurrencyStatus(Long id) {
        log.info("Toggling status for currency with id: {}", id);
        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devise non trouvée avec l'ID: " + id));

        // Prevent deactivating base currency
        if (currency.isBaseCurrency() && currency.isActive()) {
            throw new RuntimeException("Impossible de désactiver la devise de base");
        }

        currency.setActive(!currency.isActive());
        Currency updatedCurrency = currencyRepository.save(currency);
        log.info("Currency status toggled to: {} for id: {}", updatedCurrency.isActive(), id);
        return currencyMapper.toDTO(updatedCurrency);
    }

    @Transactional
    public CurrencyDTO setAsBaseCurrency(Long id) {
        log.info("Setting currency with id: {} as base currency", id);
        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devise non trouvée avec l'ID: " + id));

        // Unset current base currency
        currencyRepository.findByBaseCurrencyTrue().ifPresent(currentBase -> {
            if (!currentBase.getId().equals(id)) {
                currentBase.setBaseCurrency(false);
                currencyRepository.save(currentBase);
                log.info("Previous base currency {} unset", currentBase.getCode());
            }
        });

        currency.setBaseCurrency(true);
        // Ensure base currency is active
        currency.setActive(true);

        Currency updatedCurrency = currencyRepository.save(currency);
        log.info("Currency {} set as base currency", updatedCurrency.getCode());
        return currencyMapper.toDTO(updatedCurrency);
    }

    @Transactional(readOnly = true)
    public CurrencyStatsDTO getCurrencyStats() {
        log.info("Fetching currency statistics");
        long totalCurrencies = currencyRepository.count();
        long activeCurrencies = currencyRepository.countByActiveTrue();
        long inactiveCurrencies = currencyRepository.countByActiveFalse();
        long baseCurrencyCount = currencyRepository.countByBaseCurrencyTrue();
        boolean hasBaseCurrency = currencyRepository.existsBaseCurrency();

        return CurrencyStatsDTO.builder()
                .totalCurrencies(totalCurrencies)
                .activeCurrencies(activeCurrencies)
                .inactiveCurrencies(inactiveCurrencies)
                .baseCurrencyCount(baseCurrencyCount)
                .hasBaseCurrency(hasBaseCurrency)
                .build();
    }

    @Transactional(readOnly = true)
    public List<CurrencyDTO> getCurrenciesWithoutExchangeRate() {
        log.info("Fetching currencies without exchange rate");
        return currencyRepository.findByExchangeRateIsNull()
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CurrencyDTO> getCurrenciesByCodes(List<String> codes) {
        log.info("Fetching currencies by codes: {}", codes);
        return currencyRepository.findByCodeIn(codes)
                .stream()
                .map(currencyMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public boolean isBaseCurrency(Long id) {
        log.info("Checking if currency with id: {} is base currency", id);
        return currencyRepository.isBaseCurrency(id)
                .orElseThrow(() -> new RuntimeException("Devise non trouvée avec l'ID: " + id));
    }

    // DTO for statistics
    @Data
    @Builder
    public static class CurrencyStatsDTO {
        private long totalCurrencies;
        private long activeCurrencies;
        private long inactiveCurrencies;
        private long baseCurrencyCount;
        private boolean hasBaseCurrency;
        private List<Object[]> currencyUsage;

    }
}
