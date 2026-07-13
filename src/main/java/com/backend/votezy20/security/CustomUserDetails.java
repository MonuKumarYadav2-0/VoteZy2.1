package com.backend.votezy20.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Getter;

@Getter
public class CustomUserDetails implements UserDetails {

	private final String username;
	private final String password;
	private final String role;

	private final String orgCode;
	private final String voterCode;
	private final String electionCode;

	private final Integer id;

	public CustomUserDetails(
			Integer id,
			String username,
			String password,
			String role,
			String orgCode,
			String voterCode,
			String electionCode) {

		this.id = id;
		this.username = username;
		this.password = password;
		this.role = role;
		this.orgCode = orgCode;
		this.voterCode = voterCode;
		this.electionCode = electionCode;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {

		return List.of(
				new SimpleGrantedAuthority("ROLE_" + role));
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
}