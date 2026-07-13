package com.backend.votezy20.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.backend.votezy20.entitiy.ElectionResult;

@Repository
public interface ElectionResultRepository extends JpaRepository<ElectionResult, Integer> {
	Optional<ElectionResult> findByElectionCode(String electionCode);

	List<ElectionResult> findByOrgCode(String orgCode);

	boolean existsByElectionCode(String electionCode);

	void deleteByElectionCode(String electionCode);

	@Query("""
			SELECT er
			FROM ElectionResult er
			ORDER BY er.declaredAt DESC
			""")
	List<ElectionResult> findAllOrderByDeclaredAtDesc();

	List<ElectionResult> findByOrgCodeOrderByDeclaredAtDesc(String orgCode);
}