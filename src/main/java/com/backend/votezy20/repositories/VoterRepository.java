package com.backend.votezy20.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.votezy20.entitiy.Voter;

@Repository
public interface VoterRepository extends JpaRepository<Voter, Integer> {

	Optional<Voter> findByVoterCode(String voterCode);

	Boolean existsByVoterCode(String voterCode);

	Optional<Voter> findByEmail(String email);

	Boolean existsByEmail(String email);

	List<Voter> findByElection_ElectionCode(String electionCode);

	Page<Voter> findByElection_ElectionCode(String electionCode, Pageable pageable);

	long countByElection_Organization_OrgCode(String orgCode);

	long countByElection_ElectionCode(String electionCode);

	long countByElection_Organization_OrgCodeAndIsActive(String orgCode, Boolean isActive);
}