package com.backend.votezy20.util;

import org.springframework.security.core.context.SecurityContextHolder;

import com.backend.votezy20.security.CustomUserDetails;

public class SecurityUtil {

	public static CustomUserDetails getCurrentUser() {

		return (CustomUserDetails) SecurityContextHolder
				.getContext()
				.getAuthentication()
				.getPrincipal();
	}
	
	public static String getOrgCode() {
		return getCurrentUser().getOrgCode();
	}

	public static String getVoterCode() {
		return getCurrentUser().getVoterCode();
	}

	public static String getElectionCode() {
		return getCurrentUser().getElectionCode();
	}

	public static String getRole() {
		return getCurrentUser().getRole();
	}
}