package com.backend.votezy20.entitiy;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String orgCode;
	private String orgName;

	@Column(unique = true)
	private String email;
	private String phone;
	private String address;
	private String password;

	@OneToMany(mappedBy = "organization", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Election> elections;
	
	private Boolean isVerified;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;
	
	@PrePersist
	void onCreate(){
	    createdAt = LocalDateTime.now();
	}

}