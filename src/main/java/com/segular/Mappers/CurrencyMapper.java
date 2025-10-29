package com.segular.Mappers;


import com.segular.dto.CurrencyDTO;
import com.segular.entities.core.Currency;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;





import java.util.List;

@Mapper(componentModel = "spring")
public interface CurrencyMapper {
    CurrencyMapper INSTANCE = Mappers.getMapper(CurrencyMapper.class);
    
    CurrencyDTO toDto(Currency currency);
    Currency toEntity(CurrencyDTO currencyDTO);
    List<CurrencyDTO> toDtoList(List<Currency> currencies);
}