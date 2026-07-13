package com.backend.votezy20.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.votezy20.entitiy.Candidate;
import com.backend.votezy20.entitiy.Election;
import com.backend.votezy20.entitiy.Voter;
import com.backend.votezy20.exception.DuplicateResourceException;
import com.backend.votezy20.exception.ResourceNotFoundException;
import com.backend.votezy20.repositories.CandidateRepository;
import com.backend.votezy20.repositories.ElectionRepository;
import com.backend.votezy20.repositories.VoterRepository;
import com.backend.votezy20.requestDTO.EnrollCandidateRequest;
import com.backend.votezy20.responseDTO.CandidateResponse;
import com.backend.votezy20.service.CandidateService;
import com.backend.votezy20.util.CodeGenerator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CandidateServiceImpl implements CandidateService {
	private final CandidateRepository candidateRepo;
	private final ElectionRepository electionRepo;
	private final VoterRepository voterRepo;

	@Override
	public CandidateResponse enrollCandidate(EnrollCandidateRequest request) {

		Election election = getElection(request.getElectionCode());

		Voter voter = getVoter(request.getVoterCode());

		if (!voter.getElection().getElectionCode().equals(request.getElectionCode())) {
			throw new IllegalArgumentException("Voter does not belong to this election. So we can not enroll as candidate in this election");
		}

		if (candidateRepo.findByElection_ElectionCode(request.getElectionCode())
				.stream()
				.anyMatch(c -> c.getVoter().getVoterCode().equals(request.getVoterCode()))) {

			throw new DuplicateResourceException("Candidate already enrolled.");
		}

		Candidate candidate = Candidate.builder()
				.candidateCode(CodeGenerator.generateCandidateCode())
				.partyName(request.getPartyName())
				.partySymbolUrl(request.getPartySymbolUrl())
				.isActive(true)
				.election(election)
				.voter(voter)
				.build();

		Candidate savedCandidate = candidateRepo.save(candidate);

		return mapToResponse(savedCandidate);
	}

	@Override
	@Transactional(readOnly = true)
	public CandidateResponse getCandidate(String candidateCode) {

		Candidate candidate = candidateRepo.findByCandidateCode(candidateCode)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate not found."));

		return mapToResponse(candidate);
	}

	@Override
	@Transactional(readOnly = true)
	public List<CandidateResponse> getCandidatesByElection(String electionCode) {

		getElection(electionCode);

		return candidateRepo.findByElection_ElectionCode(electionCode)
				.stream()
				.map(this::mapToResponse)
				.toList();
	}

	@Override
	public void removeCandidate(String candidateCode) {

		Candidate candidate = candidateRepo.findByCandidateCode(candidateCode)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate not found."));

		if (Boolean.FALSE.equals(candidate.getIsActive())) {
			throw new IllegalStateException("Candidate is already removed.");
		}

		/*
		 * Soft Delete
		 */
		candidate.setIsActive(false);

		candidateRepo.save(candidate);
	}
	/* ================= Helper Methods ================= */

	private Election getElection(String electionCode) {

		return electionRepo.findByElectionCode(electionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Election not found."));
	}

	private Voter getVoter(String voterCode) {

		return voterRepo.findByVoterCode(voterCode)
				.orElseThrow(() -> new ResourceNotFoundException("Voter not found."));
	}

	

	private CandidateResponse mapToResponse(Candidate candidate) {

		return CandidateResponse.builder()
				.candidateCode(candidate.getCandidateCode())
				.name(candidate.getVoter().getName())
				.email(candidate.getVoter().getEmail())
				.partyName(candidate.getPartyName())
				.partySymbolUrl(candidate.getPartySymbolUrl())
				.isActive(candidate.getIsActive())
				.electionCode(candidate.getElection().getElectionCode())
				.build();
	}
}