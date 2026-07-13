package com.backend.votezy20.entitiy;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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

@Table(uniqueConstraints = { @UniqueConstraint(columnNames = { "election_id", "voter_id" }) })

public class Vote {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "election_id")
	private Election election;

	@ManyToOne
	@JoinColumn(name = "voter_id")
	private Voter voter;

	@ManyToOne
	@JoinColumn(name = "candidate_id")
	private Candidate candidate;

	private LocalDateTime castedAt;
}