package com.backend.votezy20.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.votezy20.entitiy.Candidate;
import com.backend.votezy20.entitiy.Election;
import com.backend.votezy20.entitiy.Vote;
import com.backend.votezy20.entitiy.Voter;
import com.backend.votezy20.exception.ResourceNotFoundException;
import com.backend.votezy20.repositories.CandidateRepository;
import com.backend.votezy20.repositories.ElectionRepository;
import com.backend.votezy20.repositories.VoteRepository;
import com.backend.votezy20.repositories.VoterRepository;
import com.backend.votezy20.requestDTO.CastVoteRequest;
import com.backend.votezy20.service.VoteService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class VoteServiceImpl implements VoteService {
	
	private final VoteRepository voteRepo;
	private final VoterRepository voterRepo;
	private final ElectionRepository electionRepo;
	private final CandidateRepository candidateRepo;
	@Override
	public String castVote(String voterCode, CastVoteRequest request) {

	    Voter voter = voterRepo.findByVoterCode(voterCode)
	            .orElseThrow(() ->
	                    new ResourceNotFoundException("Voter not found."));

	    Election election = electionRepo.findByElectionCode(request.getElectionCode())
	            .orElseThrow(() ->
	                    new ResourceNotFoundException("Election not found."));

	    Candidate candidate = candidateRepo.findByCandidateCode(request.getCandidateCode())
	            .orElseThrow(() ->
	                    new ResourceNotFoundException("Candidate not found."));

	    if (!Boolean.TRUE.equals(election.getActive())) {
	        throw new IllegalStateException("Election is not active.");
	    }

	    if (!Boolean.TRUE.equals(voter.getIsActive())) {
	        throw new IllegalStateException("Voter is inactive.");
	    }

	    if (!Boolean.TRUE.equals(candidate.getIsActive())) {
	        throw new IllegalStateException("Candidate is inactive.");
	    }

	    if (!voter.getElection().getElectionCode().equals(election.getElectionCode())) {
	        throw new IllegalArgumentException("Voter does not belong to this election.");
	    }

	    if (!candidate.getElection().getElectionCode().equals(election.getElectionCode())) {
	        throw new IllegalArgumentException("Candidate does not belong to this election.");
	    }

	    if (voteRepo.existsByVoter_VoterCodeAndElection_ElectionCode(
	            voterCode,
	            election.getElectionCode())) {

	        throw new IllegalStateException("You have already voted.");
	    }

	    Vote vote = Vote.builder()
	            .voter(voter)
	            .candidate(candidate)
	            .election(election)
	            .castedAt(LocalDateTime.now())
	            .build();

	    voteRepo.save(vote);

	    return "Vote cast successfully.";
	}

	@Override
	@Transactional(readOnly = true)
	public Long getVoteCount(String electionCode) {

	    return voteRepo.countByElection_ElectionCode(electionCode);
	}

	@Override
	@Transactional(readOnly = true)
	public Long getCandidateVoteCount(String candidateCode) {

	    return voteRepo.countByCandidate_CandidateCode(candidateCode);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean hasVoted(String voterCode, String electionCode) {

	    return voteRepo.existsByVoter_VoterCodeAndElection_ElectionCode(
	            voterCode,
	            electionCode);
	}

	@Override
	@Transactional(readOnly = true)
	
	public Map<String, Long> getElectionResult(String electionCode) {

	    List<Vote> votes = voteRepo.findByElection_ElectionCode(electionCode);

	    return votes.stream()
	            .collect(Collectors.groupingBy(
	                    vote -> vote.getCandidate().getCandidateCode(),
	                    Collectors.counting()));
	}

	
}