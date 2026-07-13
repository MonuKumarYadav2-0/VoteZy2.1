package com.backend.votezy20.serviceImpl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.votezy20.entitiy.Candidate;
import com.backend.votezy20.entitiy.Election;
import com.backend.votezy20.exception.ResourceNotFoundException;
import com.backend.votezy20.repositories.CandidateRepository;
import com.backend.votezy20.repositories.ElectionRepository;
import com.backend.votezy20.repositories.VoteRepository;
import com.backend.votezy20.repositories.VoterRepository;
import com.backend.votezy20.responseDTO.CandidateAnalyticsResponse;
import com.backend.votezy20.service.AnalyticsService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

	private final VoteRepository voteRepo;
	private final VoterRepository voterRepo;
	private final CandidateRepository candidateRepo;
	private final ElectionRepository electionRepo;

	@Override
	public Map<String, Long> getVoteDistribution(String electionCode) {

		electionRepo.findByElectionCode(electionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Election not found."));

		List<Object[]> result = voteRepo.getElectionResult(electionCode);

		Map<String, Long> response = new LinkedHashMap<>();

		for (Object[] row : result) {

			Candidate candidate = (Candidate) row[0];

			Long votes = (Long) row[1];

			response.put(candidate.getCandidateCode(), votes);
		}

		return response;
	}

	@Override
	public Double getVotingPercentage(String electionCode) {

		long totalVoters = voterRepo.findByElection_ElectionCode(electionCode).size();

		if (totalVoters == 0) {
			return 0.0;
		}

		long totalVotes = voteRepo.countByElection_ElectionCode(electionCode);

		return (totalVotes * 100.0) / totalVoters;
	}

	@Override
	public CandidateAnalyticsResponse getLeadingCandidate(String electionCode) {

		List<Object[]> result = voteRepo.getElectionResult(electionCode);

		if (result.isEmpty()) {
			throw new ResourceNotFoundException("No votes found.");
		}

		Candidate candidate = (Candidate) result.get(0)[0];

		Long votes = (Long) result.get(0)[1];

		long totalVotes = voteRepo.countByElection_ElectionCode(electionCode);

		double percentage = totalVotes == 0 ? 0.0 : (votes * 100.0) / totalVotes;

		return CandidateAnalyticsResponse.builder().candidateCode(candidate.getCandidateCode())
				.candidateName(candidate.getVoter().getName()).partyName(candidate.getPartyName())
				.partySymbolUrl(candidate.getPartySymbolUrl()).electionCode(candidate.getElection().getElectionCode())
				.totalVotes(votes).votePercentage(percentage).rank(1).winner(true).active(candidate.getIsActive())
				.build();
	}

	
	@Override
	@Transactional(readOnly = true)
	public List<CandidateAnalyticsResponse> getCandidateAnalytics(String electionCode) {

		Election election = electionRepo.findByElectionCode(electionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Election not found."));

		List<Object[]> result = voteRepo.getElectionResult(electionCode);

		long totalVotes = voteRepo.countByElection_ElectionCode(electionCode);

		List<CandidateAnalyticsResponse> response = new ArrayList<>();

		int rank = 1;

		for (Object[] row : result) {

			Candidate candidate = (Candidate) row[0];

			Long votes = (Long) row[1];

			double percentage = totalVotes == 0 ? 0.0 : (votes * 100.0) / totalVotes;

			response.add(CandidateAnalyticsResponse.builder().candidateCode(candidate.getCandidateCode())
					.candidateName(candidate.getVoter().getName()).partyName(candidate.getPartyName())
					.partySymbolUrl(candidate.getPartySymbolUrl()).electionCode(election.getElectionCode())
					.totalVotes(votes).votePercentage(percentage).rank(rank++).winner(rank == 2)
					.active(candidate.getIsActive()).build());
		}

		return response;
	}

}