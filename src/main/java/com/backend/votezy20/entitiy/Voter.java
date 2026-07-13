package com.backend.votezy20.entitiy;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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

public class Voter {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String name;
	private String email;
	private String voterCode;
	
	private String password;

	@Builder.Default
	private Boolean isPasswordSet = false;

	private LocalDateTime createdAt;

	@ManyToOne
	@JoinColumn(name = "election_id")
	private Election election;
	
	@OneToMany(mappedBy = "voter")
	private List<Candidate> candidates;

	@Builder.Default
	private Boolean isActive = true;

}
