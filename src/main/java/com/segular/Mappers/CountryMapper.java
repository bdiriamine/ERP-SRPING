package com.segular.Mappers;

import com.segular.dto.Country.CountryDTO;
import com.segular.dto.Country.CountryDetailDTO;
import com.segular.dto.Country.CountryRequestDTO;
import com.segular.entities.core.Country;
import com.segular.entities.core.Currency;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CountryMapper {

    CountryMapper INSTANCE = Mappers.getMapper(CountryMapper.class);

    @Mapping(target = "currencyId", source = "currency.id")
    @Mapping(target = "currencyCode", source = "currency.code")
    @Mapping(target = "currencyName", source = "currency.name")
    @Mapping(target = "currencySymbol", source = "currency.symbol")
    @Mapping(target = "supplierCount", expression = "java(country.getSuppliers().size())")
    @Mapping(target = "clientCount", expression = "java(country.getClients().size())")
    @Mapping(target = "warehouseCount", expression = "java(country.getWarehouses().size())")
    @Mapping(target = "taxCount", expression = "java(country.getTaxes().size())")
    @Mapping(target = "shippingZoneCount", expression = "java(country.getShippingZones().size())")
    CountryDTO toDTO(Country country);

    @Mapping(target = "currency", source = "currency")
    @Mapping(target = "suppliers", source = "suppliers")
    @Mapping(target = "clients", source = "clients")
    @Mapping(target = "warehouses", source = "warehouses")
    @Mapping(target = "taxes", source = "taxes")
    @Mapping(target = "shippingZones", source = "shippingZones")
    CountryDetailDTO toDetailDTO(Country country);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "suppliers", ignore = true)
    @Mapping(target = "clients", ignore = true)
    @Mapping(target = "warehouses", ignore = true)
    @Mapping(target = "taxes", ignore = true)
    @Mapping(target = "shippingZones", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "currency", source = "currencyId", qualifiedByName = "mapCurrencyIdToCurrency")
    Country toEntity(CountryRequestDTO countryRequestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "suppliers", ignore = true)
    @Mapping(target = "clients", ignore = true)
    @Mapping(target = "warehouses", ignore = true)
    @Mapping(target = "taxes", ignore = true)
    @Mapping(target = "shippingZones", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "currency", source = "currencyId", qualifiedByName = "mapCurrencyIdToCurrency")
    void updateEntityFromDTO(CountryRequestDTO countryRequestDTO, @org.mapstruct.MappingTarget Country country);

    @Named("mapCurrencyIdToCurrency")
    default Currency mapCurrencyIdToCurrency(Long currencyId) {
        if (currencyId == null) {
            return null;
        }
        Currency currency = new Currency();
        currency.setId(currencyId);
        return currency;
    }
}