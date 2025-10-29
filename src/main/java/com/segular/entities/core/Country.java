package com.segular.entities.core;

import com.segular.entities.sales.Client;
import com.segular.entities.inventory.Supplier;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "countries")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Country {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id ;
	
	@Column(length = 50 , nullable = false , unique = true )
	private String name ;
	
	@Column(unique = true ,nullable = false)
	private String code ;
	
    @Builder.Default
    private boolean active = true;

    @Column(length = 10)
    private String phoneCode; // Added phone code

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id")
    private Currency currency;

    @OneToMany(mappedBy = "country", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Supplier> suppliers = new HashSet<>();

    @OneToMany(mappedBy = "country", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Client> clients = new HashSet<>();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
