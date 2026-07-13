package com.backend.votezy20.entitiy;

import java.time.LocalDateTime;
import java.util.List;

import com.backend.votezy20.util.ElectionStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class Election {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String name;
	private String electionCode;

	@ManyToOne
	@JoinColumn(name = "organization_id")
	private Organization organization;

	@OneToMany(mappedBy = "election", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Voter> voters;

	@OneToMany(mappedBy = "election", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Candidate> candidates;

	@Builder.Default
	private Boolean active=false;
	
	@Enumerated(EnumType.STRING)
	@Builder.Default
	private ElectionStatus status=ElectionStatus.PENDING;

	private LocalDateTime startedAt;
	private LocalDateTime expiredAt;

}