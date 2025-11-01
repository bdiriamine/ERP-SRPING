package com.segular.controller;

import com.segular.dto.CreateCurrencyRequest;
import com.segular.dto.CurrencyDTO;
import com.segular.dto.UpdateCurrencyRequest;

import com.segular.service.CurrencyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/currencies")
@RequiredArgsConstructor
public class CurrencyController {

    private final CurrencyService currencyService;

    @GetMapping
    public ResponseEntity<List<CurrencyDTO>> getAllCurrencies() {
        List<CurrencyDTO> currencies = currencyService.getAllCurrencies();
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/active")
    public ResponseEntity<List<CurrencyDTO>> getActiveCurrencies() {
        List<CurrencyDTO> currencies = currencyService.getActiveCurrencies();
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/inactive")
    public ResponseEntity<List<CurrencyDTO>> getInactiveCurrencies() {
        List<CurrencyDTO> currencies = currencyService.getInactiveCurrencies();
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CurrencyDTO> getCurrencyById(@PathVariable Long id) {
        CurrencyDTO currency = currencyService.getCurrencyById(id);
        return ResponseEntity.ok(currency);
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<CurrencyDTO> getCurrencyByCode(@PathVariable String code) {
        CurrencyDTO currency = currencyService.getCurrencyByCode(code);
        return ResponseEntity.ok(currency);
    }

    @GetMapping("/base")
    public ResponseEntity<CurrencyDTO> getBaseCurrency() {
        CurrencyDTO currency = currencyService.getBaseCurrency();
        return ResponseEntity.ok(currency);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CurrencyDTO>> searchCurrencies(@RequestParam String q) {
        List<CurrencyDTO> currencies = currencyService.searchCurrencies(q);
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/search/active")
    public ResponseEntity<List<CurrencyDTO>> searchActiveCurrencies(@RequestParam String q) {
        List<CurrencyDTO> currencies = currencyService.searchActiveCurrencies(q);
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/stats")
    public ResponseEntity<CurrencyService.CurrencyStatsDTO> getCurrencyStats() {
        CurrencyService.CurrencyStatsDTO stats = currencyService.getCurrencyStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/exchange-rate/range")
    public ResponseEntity<List<CurrencyDTO>> getCurrenciesByExchangeRateRange(
            @RequestParam Double minRate,
            @RequestParam Double maxRate) {
        List<CurrencyDTO> currencies = currencyService.getCurrenciesByExchangeRateRange(minRate, maxRate);
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/exchange-rate/high")
    public ResponseEntity<List<CurrencyDTO>> getCurrenciesWithHighExchangeRate(@RequestParam Double threshold) {
        List<CurrencyDTO> currencies = currencyService.getCurrenciesWithHighExchangeRate(threshold);
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/exchange-rate/low")
    public ResponseEntity<List<CurrencyDTO>> getCurrenciesWithLowExchangeRate(@RequestParam Double threshold) {
        List<CurrencyDTO> currencies = currencyService.getCurrenciesWithLowExchangeRate(threshold);
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/without-exchange-rate")
    public ResponseEntity<List<CurrencyDTO>> getCurrenciesWithoutExchangeRate() {
        List<CurrencyDTO> currencies = currencyService.getCurrenciesWithoutExchangeRate();
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/by-codes")
    public ResponseEntity<List<CurrencyDTO>> getCurrenciesByCodes(@RequestParam List<String> codes) {
        List<CurrencyDTO> currencies = currencyService.getCurrenciesByCodes(codes);
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/{id}/is-base")
    public ResponseEntity<Boolean> isBaseCurrency(@PathVariable Long id) {
        boolean isBase = currencyService.isBaseCurrency(id);
        return ResponseEntity.ok(isBase);
    }

    @PostMapping
    public ResponseEntity<CurrencyDTO> createCurrency(@Valid @RequestBody CreateCurrencyRequest request) {
        CurrencyDTO createdCurrency = currencyService.createCurrency(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCurrency);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CurrencyDTO> updateCurrency(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCurrencyRequest request) {
        CurrencyDTO updatedCurrency = currencyService.updateCurrency(id, request);
        return ResponseEntity.ok(updatedCurrency);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCurrency(@PathVariable Long id) {
        currencyService.deleteCurrency(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<CurrencyDTO> toggleCurrencyStatus(@PathVariable Long id) {
        CurrencyDTO updatedCurrency = currencyService.toggleCurrencyStatus(id);
        return ResponseEntity.ok(updatedCurrency);
    }

    @PatchMapping("/{id}/set-base")
    public ResponseEntity<CurrencyDTO> setAsBaseCurrency(@PathVariable Long id) {
        CurrencyDTO updatedCurrency = currencyService.setAsBaseCurrency(id);
        return ResponseEntity.ok(updatedCurrency);
    }
    @GetMapping("/{id}/with-countries")
    public ResponseEntity<CurrencyDTO> getCurrencyWithCountries(@PathVariable Long id) {
        CurrencyDTO currency = currencyService.getCurrencyWithCountries(id);
        return ResponseEntity.ok(currency);
    }

    @GetMapping("/code/{code}/with-countries")
    public ResponseEntity<CurrencyDTO> getCurrencyByCodeWithCountries(@PathVariable String code) {
        CurrencyDTO currency = currencyService.getCurrencyByCodeWithCountries(code);
        return ResponseEntity.ok(currency);
    }

    @GetMapping("/with-countries")
    public ResponseEntity<List<CurrencyDTO>> getAllCurrenciesWithCountries() {
        List<CurrencyDTO> currencies = currencyService.getAllCurrenciesWithCountries();
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/base/with-countries")
    public ResponseEntity<CurrencyDTO> getBaseCurrencyWithCountries() {
        CurrencyDTO currency = currencyService.getBaseCurrencyWithCountries();
        return ResponseEntity.ok(currency);
    }

    @GetMapping("/active/with-countries")
    public ResponseEntity<List<CurrencyDTO>> getActiveCurrenciesWithCountries() {
        List<CurrencyDTO> currencies = currencyService.getActiveCurrenciesWithCountries();
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/{id}/country-count")
    public ResponseEntity<Long> getCountryCountForCurrency(@PathVariable Long id) {
        long count = currencyService.getCountryCountForCurrency(id);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/usage/min-countries")
    public ResponseEntity<List<CurrencyDTO>> getCurrenciesWithMinCountryUsage(
            @RequestParam(defaultValue = "1") long minCountries) {
        List<CurrencyDTO> currencies = currencyService.getCurrenciesWithMinCountryUsage(minCountries);
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/stats/with-countries")
    public ResponseEntity<CurrencyService.CurrencyStatsDTO> getCurrencyStatsWithCountries() {
        CurrencyService.CurrencyStatsDTO stats = currencyService.getCurrencyStatsWithCountries();
        return ResponseEntity.ok(stats);
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<CurrencyDTO> activateCurrency(@PathVariable Long id) {
        CurrencyService.CurrencyStatsDTO stats = currencyService.getCurrencyStats();
        UpdateCurrencyRequest request = new UpdateCurrencyRequest();
        request.setActive(true);
        return updateCurrency(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<CurrencyDTO> deactivateCurrency(@PathVariable Long id) {
        // Check if trying to deactivate base currency
        if (currencyService.isBaseCurrency(id)) {
            throw new RuntimeException("Impossible de désactiver la devise de base");
        }

        UpdateCurrencyRequest request = new UpdateCurrencyRequest();
        request.setActive(false);
        return updateCurrency(id, request);
    }
}