package com.segular.entities.inventory;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "units")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder


public class Unit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY )
	private long id ;
	
	@Column(length = 10 , unique = true , nullable = false)
	private String code ;
	
	@Column(length = 50 ,unique = true , nullable = false)
	private String name ;
	
	@Column(length = 100)
	private String description ;
	
    @Builder.Default
    private boolean active = true;
	
    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
	
    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}
