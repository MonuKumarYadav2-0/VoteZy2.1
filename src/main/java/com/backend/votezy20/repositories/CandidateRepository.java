package com.backend.votezy20.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.votezy20.entitiy.Candidate;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Integer> {

	Optional<Candidate> findByCandidateCode(String CandidateCode);

	Boolean existsByCandidateCode(String candidateCode);

	Boolean existsByCandidateCodeAndElection_ElectionCode(String CandidateCode, String electionCode);

	List<Candidate> findByElection_ElectionCode(String electionCode);

	boolean existsByElection_ElectionCodeAndVoter_VoterCode(String electionCode, String voterCode);

	long countByElection_Organization_OrgCode(String orgCode);

	long countByElection_ElectionCode(String electionCode);
}