package com.segular.entities.core;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.segular.entities.core.Country;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "currencies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long  id ;

    @Column(length = 3 ,nullable = false, unique = true)
    private String code ;

    @Column(length = 50 , nullable = false,unique = true)
    private String name ;

    @Column(length = 3 , nullable = false,unique = true)
    private String symbol ;

    @Column(name = "exchange_rate" ,precision = 15 ,scale = 6)
    private BigDecimal exchangeRate  ;

    @Column(name = "is_base_currency")
    @Builder.Default
    private boolean baseCurrency = false;

    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "currency", fetch = FetchType.LAZY)
    @Builder.Default
    @JsonIgnore
    private Set<Country> countries = new HashSet<>();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();



}
