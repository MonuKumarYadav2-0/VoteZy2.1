package com.backend.votezy20.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtAuthenticationFilter jwtFilter;
	private final JwtAuthenticationEntryPoint entryPoint;
	private final JwtAccessDeniedHandler accessDeniedHandler;

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http)
			throws Exception {

		http.csrf(csrf -> csrf.disable())

				.cors(Customizer.withDefaults())

				.sessionManagement(session -> session
						.sessionCreationPolicy(
								SessionCreationPolicy.STATELESS))

				.exceptionHandling(exception -> exception
						.authenticationEntryPoint(entryPoint)
						.accessDeniedHandler(accessDeniedHandler))

				.authorizeHttpRequests(auth -> auth

						/*
						 * Public APIs
						 */
						.requestMatchers(
								"/api/org/register",
								"/api/org/login",
								"/api/org/verify_otp",

								"/api/voter/login",
								"/api/voter/set_password",

								"/api/result/**",

								"/ws/**")
						.permitAll()

						/*
						 * Organization(Admin)
						 */
						.requestMatchers(
								"/api/org/**",
								"/api/election/**",
								"/api/candidate/**")
						.hasRole("ADMIN")

						/*
						 * Voter
						 */
						.requestMatchers(
								"/api/vote/**",
								"/api/voter/profile/**")
						.hasRole("VOTER")

						.anyRequest()
						.authenticated())

				.addFilterBefore(jwtFilter,
						UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	AuthenticationManager authenticationManager(
			AuthenticationConfiguration configuration)
			throws Exception {

		return configuration.getAuthenticationManager();
	}

}