package com.backend.votezy20.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.backend.votezy20.entitiy.Organization;
import com.backend.votezy20.entitiy.Voter;
import com.backend.votezy20.repositories.OrgRepository;
import com.backend.votezy20.repositories.VoterRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final OrgRepository orgRepository;
	private final VoterRepository voterRepository;

	@Override
	public UserDetails loadUserByUsername(String email)
			throws UsernameNotFoundException {

		/*
		 * Organization Login
		 */
		Organization organization = orgRepository.findByEmail(email).orElse(null);

		if (organization != null) {

			return new CustomUserDetails(
					organization.getId(),
					organization.getEmail(),
					organization.getPassword(),
					"ADMIN",
					organization.getOrgCode(),
					null,
					null);
		}

		/*
		 * Voter Login
		 */
		Voter voter = voterRepository.findByEmail(email).orElse(null);

		if (voter != null) {

			return new CustomUserDetails(
					voter.getId(),
					voter.getEmail(),
					voter.getPassword(),
					"VOTER",
					voter.getElection()
							.getOrganization()
							.getOrgCode(),
					voter.getVoterCode(),
					voter.getElection()
							.getElectionCode());
		}

		throw new UsernameNotFoundException("User not found with email : " + email);
	}

}