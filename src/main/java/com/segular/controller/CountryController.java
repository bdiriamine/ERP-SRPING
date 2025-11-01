package com.segular.controller;


import com.segular.dto.Country.CountryDTO;
import com.segular.dto.Country.CountryDetailDTO;
import com.segular.dto.Country.CountryRequestDTO;
import com.segular.service.CountryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/countries")
@RequiredArgsConstructor
@Tag(name = "Country Management", description = "APIs for managing countries")
@SecurityRequirement(name = "bearerAuth")
public class CountryController {

    private final CountryService countryService;

    @Operation(summary = "Get all countries", description = "Retrieve a list of all countries")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved countries"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<List<CountryDTO>> getAllCountries() {
        List<CountryDTO> countries = countryService.getAllCountries();
        return ResponseEntity.ok(countries);
    }

    @Operation(summary = "Get active countries", description = "Retrieve a list of active countries only")
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<List<CountryDTO>> getActiveCountries() {
        List<CountryDTO> countries = countryService.getActiveCountries();
        return ResponseEntity.ok(countries);
    }

    @Operation(summary = "Get country by ID", description = "Retrieve a specific country by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Country found"),
            @ApiResponse(responseCode = "404", description = "Country not found")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<CountryDTO> getCountryById(
            @Parameter(description = "Country ID") @PathVariable Long id) {
        CountryDTO country = countryService.getCountryById(id);
        return ResponseEntity.ok(country);
    }

    @Operation(summary = "Get country details", description = "Retrieve detailed information about a country including all relationships")
    @GetMapping("/{id}/details")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<CountryDetailDTO> getCountryDetailById(
            @Parameter(description = "Country ID") @PathVariable Long id) {
        CountryDetailDTO country = countryService.getCountryDetailById(id);
        return ResponseEntity.ok(country);
    }

    @Operation(summary = "Get country by code", description = "Retrieve a country by its code (e.g., US, FR)")
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<CountryDTO> getCountryByCode(
            @Parameter(description = "Country code") @PathVariable String code) {
        CountryDTO country = countryService.getCountryByCode(code);
        return ResponseEntity.ok(country);
    }

    @Operation(summary = "Get country with suppliers and clients", description = "Retrieve country details including suppliers and clients")
    @GetMapping("/{id}/with-suppliers-clients")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<CountryDetailDTO> getCountryWithSuppliersAndClients(
            @Parameter(description = "Country ID") @PathVariable Long id) {
        CountryDetailDTO country = countryService.getCountryWithSuppliersAndClients(id);
        return ResponseEntity.ok(country);
    }

    @Operation(summary = "Get country with warehouses and taxes", description = "Retrieve country details including warehouses and taxes")
    @GetMapping("/{id}/with-warehouses-taxes")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<CountryDetailDTO> getCountryWithWarehousesAndTaxes(
            @Parameter(description = "Country ID") @PathVariable Long id) {
        CountryDetailDTO country = countryService.getCountryWithWarehousesAndTaxes(id);
        return ResponseEntity.ok(country);
    }

    @Operation(summary = "Get country with shipping zones", description = "Retrieve country details including shipping zones")
    @GetMapping("/{id}/with-shipping-zones")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<CountryDetailDTO> getCountryWithShippingZones(
            @Parameter(description = "Country ID") @PathVariable Long id) {
        CountryDetailDTO country = countryService.getCountryWithShippingZones(id);
        return ResponseEntity.ok(country);
    }

    @Operation(summary = "Get countries by currency", description = "Retrieve countries that use a specific currency")
    @GetMapping("/currency/{currencyId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<List<CountryDTO>> getCountriesByCurrency(
            @Parameter(description = "Currency ID") @PathVariable Long currencyId) {
        List<CountryDTO> countries = countryService.getCountriesByCurrency(currencyId);
        return ResponseEntity.ok(countries);
    }

    @Operation(summary = "Search countries", description = "Search countries by name")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<List<CountryDTO>> searchCountries(
            @Parameter(description = "Search query") @RequestParam String q) {
        List<CountryDTO> countries = countryService.searchCountries(q);
        return ResponseEntity.ok(countries);
    }

    @Operation(summary = "Search active countries", description = "Search only active countries by name")
    @GetMapping("/search/active")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<List<CountryDTO>> searchActiveCountries(
            @Parameter(description = "Country name to search") @RequestParam String name) {
        List<CountryDTO> countries = countryService.searchActiveCountries(name);
        return ResponseEntity.ok(countries);
    }

    @Operation(summary = "Get countries with phone code", description = "Retrieve countries that have a phone code")
    @GetMapping("/with-phone-code")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<List<CountryDTO>> getCountriesWithPhoneCode() {
        List<CountryDTO> countries = countryService.getCountriesWithPhoneCode();
        return ResponseEntity.ok(countries);
    }

    @Operation(summary = "Get countries with minimum suppliers", description = "Retrieve countries with at least the specified number of suppliers")
    @GetMapping("/with-min-suppliers")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<List<CountryDTO>> getCountriesWithMinSuppliers(
            @Parameter(description = "Minimum number of suppliers") @RequestParam(defaultValue = "1") int minSuppliers) {
        List<CountryDTO> countries = countryService.getCountriesWithMinSuppliers(minSuppliers);
        return ResponseEntity.ok(countries);
    }

    @Operation(summary = "Get countries with minimum clients", description = "Retrieve countries with at least the specified number of clients")
    @GetMapping("/with-min-clients")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<List<CountryDTO>> getCountriesWithMinClients(
            @Parameter(description = "Minimum number of clients") @RequestParam(defaultValue = "1") int minClients) {
        List<CountryDTO> countries = countryService.getCountriesWithMinClients(minClients);
        return ResponseEntity.ok(countries);
    }

    @Operation(summary = "Get country statistics", description = "Retrieve statistics about countries")
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<CountryService.CountryStatsDTO> getCountryStats() {
        CountryService.CountryStatsDTO stats = countryService.getCountryStats();
        return ResponseEntity.ok(stats);
    }

    @Operation(summary = "Check if country exists by name", description = "Check if a country with the given name exists")
    @GetMapping("/exists/name/{name}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<Boolean> existsByName(
            @Parameter(description = "Country name") @PathVariable String name) {
        boolean exists = countryService.existsByName(name);
        return ResponseEntity.ok(exists);
    }

    @Operation(summary = "Check if country exists by code", description = "Check if a country with the given code exists")
    @GetMapping("/exists/code/{code}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<Boolean> existsByCode(
            @Parameter(description = "Country code") @PathVariable String code) {
        boolean exists = countryService.existsByCode(code);
        return ResponseEntity.ok(exists);
    }

    @Operation(summary = "Create a new country", description = "Create a new country with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Country created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "409", description = "Country with same code already exists")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CountryDTO> createCountry(
            @Valid @RequestBody CountryRequestDTO countryRequestDTO) {
        CountryDTO createdCountry = countryService.createCountry(countryRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCountry);
    }

    @Operation(summary = "Update a country", description = "Update an existing country with the provided details")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CountryDTO> updateCountry(
            @Parameter(description = "Country ID") @PathVariable Long id,
            @Valid @RequestBody CountryRequestDTO countryRequestDTO) {
        CountryDTO updatedCountry = countryService.updateCountry(id, countryRequestDTO);
        return ResponseEntity.ok(updatedCountry);
    }

    @Operation(summary = "Delete a country", description = "Delete a country by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Country deleted successfully"),
            @ApiResponse(responseCode = "409", description = "Country has dependencies and cannot be deleted")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCountry(
            @Parameter(description = "Country ID") @PathVariable Long id) {
        countryService.deleteCountry(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Toggle country status", description = "Activate or deactivate a country")
    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CountryDTO> toggleCountryStatus(
            @Parameter(description = "Country ID") @PathVariable Long id) {
        CountryDTO updatedCountry = countryService.toggleStatus(id);
        return ResponseEntity.ok(updatedCountry);
    }
}