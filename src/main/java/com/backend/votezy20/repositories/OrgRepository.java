package com.backend.votezy20.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.votezy20.entitiy.Organization;

@Repository
public interface OrgRepository extends JpaRepository<Organization, Integer> {

	Optional<Organization> findByOrgCode(String orgCode);

	Boolean existsByOrgCode(String orgCode);

	Optional<Organization> findByEmail(String email);

	Boolean existsByEmail(String email);
}