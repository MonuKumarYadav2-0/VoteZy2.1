package com.backend.votezy20.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.votezy20.entitiy.Election;
import com.backend.votezy20.util.ElectionStatus;

@Repository
public interface ElectionRepository extends JpaRepository<Election, Integer> {

	Optional<Election> findByElectionCode(String electionCode);

	Boolean existsByElectionCode(String electionCode);

	Optional<Election> findByElectionCodeAndOrganization_OrgCode(String electionCode, String orgCode);

	Boolean existsByElectionCodeAndOrganization_OrgCode(String electionCode, String orgCode);

	List<Election> findByOrganization_OrgCode(String orgCode);

	List<Election> findByOrganization_OrgCodeAndActive(String orgCode, Boolean active);

	List<Election> findByVoters_VoterCode(String voterCode);

	long countByOrganization_OrgCode(String orgCode);

	long countByOrganization_OrgCodeAndActive(String orgCode, Boolean active);

	//======================= FOR SCHEDULING=========================
	
	List<Election> findByStatusAndStartedAtLessThanEqual(ElectionStatus status, LocalDateTime time);

	List<Election> findByStatusAndExpiredAtLessThanEqual(ElectionStatus status, LocalDateTime time);
}