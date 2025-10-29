package com.segular.entities.inventory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "categories")
@Builder

public class Category {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	 private long id ;

	@Column(length = 50 , nullable = false , unique = true )
	private String name ;
	
    @Column(columnDefinition = "TEXT")
    private String description;
	
	@ManyToOne(fetch = FetchType.LAZY) 
	@JoinColumn(name = "parent_id")
	private Category parent ;
	
    @OneToMany(mappedBy = "parent")
    @Builder.Default
    private List<Category> subCategories = new ArrayList<>();
    @Builder.Default
    private boolean active = true;
	
	@OneToMany(mappedBy = "category")
    @JsonIgnore
	private List<Product> product ;
	
    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
