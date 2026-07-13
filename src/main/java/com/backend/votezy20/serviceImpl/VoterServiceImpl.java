package com.backend.votezy20.serviceImpl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.backend.votezy20.entitiy.Election;
import com.backend.votezy20.entitiy.Voter;
import com.backend.votezy20.exception.DuplicateResourceException;
import com.backend.votezy20.exception.ResourceNotFoundException;
import com.backend.votezy20.repositories.ElectionRepository;
import com.backend.votezy20.repositories.VoterRepository;
import com.backend.votezy20.requestDTO.AddSingleVoterRequest;
import com.backend.votezy20.requestDTO.SetPasswordRequest;
import com.backend.votezy20.requestDTO.VoterLoginRequest;
import com.backend.votezy20.responseDTO.AuthResponse;
import com.backend.votezy20.responseDTO.VoterProfileResponse;
import com.backend.votezy20.security.JwtService;
import com.backend.votezy20.service.EmailService;
import com.backend.votezy20.service.VoterService;
import com.backend.votezy20.util.CodeGenerator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class VoterServiceImpl implements VoterService {
	private final VoterRepository voterRepo;
	private final ElectionRepository electionRepo;
	private final PasswordEncoder passwordEncoder;
	private final EmailService emailService;
	private final JwtService jwtService;

	@Override
	public String uploadVoter(String electionCode, MultipartFile file) {

		try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {

			Election election = getElection(electionCode);

			String line;

			boolean skipHeader = true;

			while ((line = reader.readLine()) != null) {

				if (skipHeader) {
					skipHeader = false;
					continue;
				}

				String[] data = line.split(",");

				String name = data[0].trim();

				String email = data[1].trim();

				if (voterRepo.existsByEmail(email)) {
					continue;
				}

				Voter voter = Voter.builder().name(name).email(email).voterCode(CodeGenerator.generateVoterCode())
						.election(election).isActive(true).isPasswordSet(false).build();

				voterRepo.save(voter);

				String token = UUID.randomUUID().toString();

				emailService.sendVoterInviteEmail(email, name, token);
			}

			return "Voters uploaded successfully.";

		} catch (IOException e) {

			throw new RuntimeException("Unable to process CSV file.");
		}
	}

	@Override
	public String addSingleVoter(String electionCode, AddSingleVoterRequest request) {

		if (voterRepo.existsByEmail(request.getEmail())) {

			throw new DuplicateResourceException("Voter already exists with this email.");
		}

		Election election = getElection(electionCode);

		Voter voter = Voter.builder().name(request.getName()).email(request.getEmail())
				.voterCode(CodeGenerator.generateVoterCode()).election(election).isActive(true).isPasswordSet(false)
				.build();

		voterRepo.save(voter);

		String token = UUID.randomUUID().toString();

		emailService.sendVoterInviteEmail(voter.getEmail(), voter.getName(), token);

		return "Voter added successfully.";
	}

	@Override
	public String setPassword(SetPasswordRequest request) {

		String email = jwtService.extractUsername(request.getToken());

		Voter voter = voterRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Voter not found."));

		if (Boolean.TRUE.equals(voter.getIsPasswordSet())) {

			throw new IllegalStateException("Password has already been configured.");
		}

		voter.setPassword(passwordEncoder.encode(request.getPassword()));

		voter.setIsPasswordSet(true);

		voterRepo.save(voter);

		emailService.sendPasswordSetupConfirmation(voter.getEmail(), voter.getName());

		return "Password configured successfully.";
	}

	@Override
	public AuthResponse voterLogin(VoterLoginRequest request) {

		Voter voter = voterRepo.findByEmail(request.getEmail())
				.orElseThrow(() -> new ResourceNotFoundException("Voter not found."));

		if (!Boolean.TRUE.equals(voter.getIsPasswordSet())) {

			throw new IllegalStateException("Please configure your password first.");
		}

		if (!Boolean.TRUE.equals(voter.getIsActive())) {

			throw new IllegalStateException("Voter account is inactive.");
		}

		if (!passwordEncoder.matches(request.getPassword(), voter.getPassword())) {

			throw new IllegalArgumentException("Invalid email or password.");
		}

		Map<String, Object> claims = new HashMap<>();

		claims.put("role", "VOTER");
		claims.put("orgCode", voter.getElection().getOrganization().getOrgCode());

		claims.put("electionCode", voter.getElection().getElectionCode());

		claims.put("voterCode", voter.getVoterCode());

		UserDetails userDetails = User.builder().username(voter.getEmail()).password(voter.getPassword()).roles("VOTER")
				.build();
        String token=jwtService.generateToken(claims, userDetails);
		 return AuthResponse.builder()
				.token(token)
				.role("VOTER")
				.code(voter.getVoterCode())
				.name(voter.getName())
				.build();
	}

	@Override
	@Transactional(readOnly = true)
	public List<VoterProfileResponse> getAllVoters(String electionCode) {

		getElection(electionCode);

		return voterRepo.findByElection_ElectionCode(electionCode).stream().map(this::mapToResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Page<VoterProfileResponse> getPaginatedVoter(
	        String electionCode,
	        Pageable pageable) {

	    getElection(electionCode);

	    return voterRepo.findByElection_ElectionCode(electionCode, pageable)
	            .map(this::mapToResponse);
	}

	@Override
	public String toggleVoterStatus(String voterCode, String electionCode) {

		Voter voter = voterRepo.findByVoterCode(voterCode)
				.orElseThrow(() -> new ResourceNotFoundException("Voter not found."));

		if (!voter.getElection().getElectionCode().equals(electionCode)) {
			throw new IllegalArgumentException("Voter does not belong to this election.");
		}

		voter.setIsActive(!voter.getIsActive());

		voterRepo.save(voter);

		return voter.getIsActive() ? "Voter activated successfully." : "Voter deactivated successfully.";
	}

	@Override
	@Transactional(readOnly = true)
	public VoterProfileResponse getVoter(String voterCode) {

		Voter voter = getVoterInternal(voterCode);

		return mapToResponse(voter);
	}

	@Override
	public void deleteVoter(String voterCode) {

		Voter voter = getVoterInternal(voterCode);

		if (voter.getCandidates() != null && !voter.getCandidates().isEmpty()) {
			throw new IllegalStateException(
					"Candidate cannot be deleted because the voter is enrolled as a candidate.");
		}

		voterRepo.delete(voter);
	}

	/* ================= Helper ================= */

	private Election getElection(String electionCode) {

		return electionRepo.findByElectionCode(electionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Election not found."));
	}

	private Voter getVoterInternal(String voterCode) {

		return voterRepo.findByVoterCode(voterCode)
				.orElseThrow(() -> new ResourceNotFoundException("Voter not found."));
	}

	/* ================= Mapping ================= */

	private VoterProfileResponse mapToResponse(Voter voter) {

		return VoterProfileResponse.builder().voterCode(voter.getVoterCode()).name(voter.getName())
				.email(voter.getEmail()).isActive(voter.getIsActive()).isPasswordSet(voter.getIsPasswordSet())
				.createdAt(voter.getCreatedAt()).orgCode(voter.getElection().getOrganization().getOrgCode()).build();
	}

}