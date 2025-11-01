package com.segular.service;


import com.segular.Mappers.CountryMapper;
import com.segular.dto.Country.CountryDTO;
import com.segular.dto.Country.CountryDetailDTO;
import com.segular.dto.Country.CountryRequestDTO;
import com.segular.entities.core.Country;

import com.segular.repository.CountryRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CountryService {

    private final CountryRepository countryRepository;
    private final CountryMapper countryMapper;

    @Transactional(readOnly = true)
    public List<CountryDTO> getAllCountries() {
        log.info("Fetching all countries");
        return countryRepository.findAllWithCurrencyBy()
                .stream()
                .map(countryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CountryDTO> getActiveCountries() {
        log.info("Fetching all active countries");
        return countryRepository.findByActiveTrue()
                .stream()
                .map(countryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CountryDTO getCountryById(Long id) {
        log.info("Fetching country with id: {}", id);
        Country country = countryRepository.findWithCurrencyById(id)
                .orElseThrow(() -> new RuntimeException("Country not found with id: " + id));
        return countryMapper.toDTO(country);
    }

    @Transactional(readOnly = true)
    public CountryDetailDTO getCountryDetailById(Long id) {
        log.info("Fetching country details with id: {}", id);
        Country country = countryRepository.findWithDetailsById(id)
                .orElseThrow(() -> new RuntimeException("Country not found with id: " + id));
        return countryMapper.toDetailDTO(country);
    }

    @Transactional(readOnly = true)
    public CountryDTO getCountryByCode(String code) {
        log.info("Fetching country with code: {}", code);
        Country country = countryRepository.findWithCurrencyByCode(code)
                .orElseThrow(() -> new RuntimeException("Country not found with code: " + code));
        return countryMapper.toDTO(country);
    }

    @Transactional(readOnly = true)
    public CountryDetailDTO getCountryWithSuppliersAndClients(Long id) {
        log.info("Fetching country with suppliers and clients for id: {}", id);
        Country country = countryRepository.findWithSuppliersAndClientsById(id)
                .orElseThrow(() -> new RuntimeException("Country not found with id: " + id));
        return countryMapper.toDetailDTO(country);
    }

    @Transactional(readOnly = true)
    public CountryDetailDTO getCountryWithWarehousesAndTaxes(Long id) {
        log.info("Fetching country with warehouses and taxes for id: {}", id);
        Country country = countryRepository.findWithWarehousesAndTaxesById(id)
                .orElseThrow(() -> new RuntimeException("Country not found with id: " + id));
        return countryMapper.toDetailDTO(country);
    }

    @Transactional(readOnly = true)
    public CountryDetailDTO getCountryWithShippingZones(Long id) {
        log.info("Fetching country with shipping zones for id: {}", id);
        Country country = countryRepository.findWithShippingZonesById(id)
                .orElseThrow(() -> new RuntimeException("Country not found with id: " + id));
        return countryMapper.toDetailDTO(country);
    }

    @Transactional(readOnly = true)
    public List<CountryDTO> getCountriesByCurrency(Long currencyId) {
        log.info("Fetching countries for currency id: {}", currencyId);
        return countryRepository.findByCurrencyId(currencyId)
                .stream()
                .map(countryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CountryDTO> searchCountries(String searchTerm) {
        log.info("Searching countries with term: {}", searchTerm);
        return countryRepository.searchByNameOrCode(searchTerm)
                .stream()
                .map(countryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CountryDTO> searchActiveCountries(String name) {
        log.info("Searching active countries with name: {}", name);
        return countryRepository.findByActiveAndNameContaining(true, name)
                .stream()
                .map(countryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CountryDTO> getCountriesWithPhoneCode() {
        log.info("Fetching countries with phone code");
        return countryRepository.findCountriesWithPhoneCode()
                .stream()
                .map(countryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CountryDTO> getCountriesWithMinSuppliers(int minSuppliers) {
        log.info("Fetching countries with at least {} suppliers", minSuppliers);
        return countryRepository.findCountriesWithMinSuppliers(minSuppliers)
                .stream()
                .map(countryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CountryDTO> getCountriesWithMinClients(int minClients) {
        log.info("Fetching countries with at least {} clients", minClients);
        return countryRepository.findCountriesWithMinClients(minClients)
                .stream()
                .map(countryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CountryDTO createCountry(CountryRequestDTO countryRequestDTO) {
        log.info("Creating new country: {}", countryRequestDTO.getName());

        // Check if country with same name already exists
        if (countryRepository.existsByName(countryRequestDTO.getName())) {
            throw new RuntimeException("Country with name '" + countryRequestDTO.getName() + "' already exists");
        }

        // Check if country with same code already exists
        if (countryRepository.existsByCode(countryRequestDTO.getCode())) {
            throw new RuntimeException("Country with code '" + countryRequestDTO.getCode() + "' already exists");
        }

        Country country = countryMapper.toEntity(countryRequestDTO);
        Country savedCountry = countryRepository.save(country);
        log.info("Country created successfully with id: {}", savedCountry.getId());
        return countryMapper.toDTO(savedCountry);
    }

    @Transactional
    public CountryDTO updateCountry(Long id, CountryRequestDTO countryRequestDTO) {
        log.info("Updating country with id: {}", id);

        Country existingCountry = countryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Country not found with id: " + id));

        // Check if another country with same name exists
        if (countryRepository.existsByNameAndIdNot(countryRequestDTO.getName(), id)) {
            throw new RuntimeException("Country with name '" + countryRequestDTO.getName() + "' already exists");
        }

        // Check if another country with same code exists
        if (countryRepository.existsByCodeAndIdNot(countryRequestDTO.getCode(), id)) {
            throw new RuntimeException("Country with code '" + countryRequestDTO.getCode() + "' already exists");
        }

        countryMapper.updateEntityFromDTO(countryRequestDTO, existingCountry);
        Country updatedCountry = countryRepository.save(existingCountry);
        log.info("Country updated successfully with id: {}", id);
        return countryMapper.toDTO(updatedCountry);
    }

    @Transactional
    public void deleteCountry(Long id) {
        log.info("Deleting country with id: {}", id);
        Country country = countryRepository.findWithDetailsById(id)
                .orElseThrow(() -> new RuntimeException("Country not found with id: " + id));

        // Check if country has associated entities
        if (!country.getSuppliers().isEmpty()) {
            throw new RuntimeException("Cannot delete country. It has " + country.getSuppliers().size() + " associated suppliers.");
        }

        if (!country.getClients().isEmpty()) {
            throw new RuntimeException("Cannot delete country. It has " + country.getClients().size() + " associated clients.");
        }

        if (!country.getWarehouses().isEmpty()) {
            throw new RuntimeException("Cannot delete country. It has " + country.getWarehouses().size() + " associated warehouses.");
        }

        if (!country.getTaxes().isEmpty()) {
            throw new RuntimeException("Cannot delete country. It has " + country.getTaxes().size() + " associated taxes.");
        }

        countryRepository.delete(country);
        log.info("Country deleted successfully with id: {}", id);
    }

    @Transactional
    public CountryDTO toggleStatus(Long id) {
        log.info("Toggling status for country with id: {}", id);
        Country country = countryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Country not found with id: " + id));
        country.setActive(!country.isActive());
        Country updatedCountry = countryRepository.save(country);
        log.info("Country status toggled to: {} for id: {}", updatedCountry.isActive(), id);
        return countryMapper.toDTO(updatedCountry);
    }

    @Transactional(readOnly = true)
    public CountryStatsDTO getCountryStats() {
        log.info("Fetching country statistics");
        long totalCountries = countryRepository.count();
        long activeCountries = countryRepository.countActiveCountries();
        List<Object[]> currencyStats = countryRepository.countCountriesByCurrency();

        return CountryStatsDTO.builder()
                .totalCountries(totalCountries)
                .activeCountries(activeCountries)
                .inactiveCountries(totalCountries - activeCountries)
                .currencyDistribution(currencyStats)
                .build();
    }

    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return countryRepository.existsByName(name);
    }

    @Transactional(readOnly = true)
    public boolean existsByCode(String code) {
        return countryRepository.existsByCode(code);
    }

    // Statistics DTO
    @Data
    @Builder
    public static class CountryStatsDTO {
        private long totalCountries;
        private long activeCountries;
        private long inactiveCountries;
        private List<Object[]> currencyDistribution;
    }
}