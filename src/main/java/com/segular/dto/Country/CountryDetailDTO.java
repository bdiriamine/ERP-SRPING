package com.segular.dto.Country;



import com.segular.dto.AddressDto;
import com.segular.dto.ClientDTO;
import com.segular.dto.CurrencyDTO;
import com.segular.dto.ShippingZone.ShippingZoneDTO;
import com.segular.dto.SupplierDTO;
import com.segular.dto.Tax.TaxDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountryDetailDTO {
    private Long id;
    private String name;
    private String code;
    private boolean active;
    private String phoneCode;
    private CurrencyDTO currency;
    private Set<SupplierDTO> suppliers;
    private Set<ClientDTO> clients;
    private Set<AddressDto.WarehouseDTO> warehouses;
    private Set<TaxDTO> taxes;
    private Set<ShippingZoneDTO> shippingZones;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}