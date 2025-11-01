package com.segular.Mappers;


import com.segular.dto.CountryInfoDTO;
import com.segular.dto.CreateCurrencyRequest;
import com.segular.dto.CurrencyDTO;
import com.segular.dto.UpdateCurrencyRequest;
import com.segular.entities.core.Country;
import com.segular.entities.core.Currency;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;





import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface CurrencyMapper {

    CurrencyMapper INSTANCE = Mappers.getMapper(CurrencyMapper.class);

    @Mapping(target = "countries", source = "countries", qualifiedByName = "mapCountries")
    @Mapping(target = "countryCount", expression = "java(currency.getCountries().size())")
    CurrencyDTO toDTO(Currency currency);

    @Mapping(target = "id",ignore = true)
    @Mapping(target = "code",source = "code")
    @Mapping(target ="baseCurrency", source = "isBaseCurrency")
    @Mapping(target = "countries" ,ignore = true)
    @Mapping(target = "active" ,constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Currency toEntity(CreateCurrencyRequest createCurrencyRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "baseCurrency", source = "isBaseCurrency")
    @Mapping(target = "countries", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDTO(UpdateCurrencyRequest updateCurrencyRequest, @org.mapstruct.MappingTarget Currency currency);


    @Named("mapBaseCurrency")
    default boolean mapBaseCurrency(Boolean isBaseCurrency) {
        return isBaseCurrency != null ? isBaseCurrency : false;
    }

    @Named("mapActive")
    default boolean mapActive(Boolean active) {
        return active != null ? active : true;
    }

    @Named("mapCountries")
    default Set<CountryInfoDTO> mapCountries(Set<Country> countries) {
        if (countries == null) {
            return Set.of();
        }
        return countries.stream()
                .map(this::mapToCountryInfoDTO)
                .collect(Collectors.toSet());
    }
    default CountryInfoDTO mapToCountryInfoDTO(com.segular.entities.core.Country country) {
        return CountryInfoDTO.builder()
                .id(country.getId())
                .name(country.getName())
                .code(country.getCode())
                .active(country.isActive())
                .phoneCode(country.getPhoneCode())
                .build();
    }
}