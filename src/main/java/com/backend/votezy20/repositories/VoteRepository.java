package com.backend.votezy20.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.backend.votezy20.entitiy.Vote;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Integer> {
	 boolean existsByVoter_VoterCodeAndElection_ElectionCode(
	            String voterCode,
	            String electionCode);

	    long countByElection_ElectionCode(String electionCode);

	    long countByCandidate_CandidateCode(String candidateCode);

	    List<Vote> findByElection_ElectionCode(String electionCode);
	    
	    @Query("""
	    		SELECT v.candidate, COUNT(v)
	    		FROM Vote v
	    		WHERE v.election.electionCode = :electionCode
	    		GROUP BY v.candidate
	    		ORDER BY COUNT(v) DESC
	    		""")
	    		List<Object[]> getElectionResult(String electionCode);
	    		
	    		long countByElection_Organization_OrgCode(String orgCode);
}