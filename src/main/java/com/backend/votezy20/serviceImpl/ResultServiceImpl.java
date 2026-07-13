package com.backend.votezy20.serviceImpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.votezy20.entitiy.Candidate;
import com.backend.votezy20.entitiy.Election;
import com.backend.votezy20.entitiy.ElectionResult;
import com.backend.votezy20.exception.ResourceNotFoundException;
import com.backend.votezy20.repositories.ElectionRepository;
import com.backend.votezy20.repositories.ElectionResultRepository;
import com.backend.votezy20.repositories.VoteRepository;
import com.backend.votezy20.responseDTO.ElectionResultResponse;
import com.backend.votezy20.service.ResultService;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ResultServiceImpl implements ResultService {
	private final ElectionRepository electionRepo;
	private final ElectionResultRepository resultRepo;
	private final VoteRepository voteRepo;

	private final  ObjectMapper objectMapper=new ObjectMapper();// WE MUST HAVE TO MAKE A CONFIG CLASS FOR IT , BUT I AM NOT DOING THIS

	@Override
	public ElectionResultResponse declareResult(String electionCode) {

		if (resultRepo.existsByElectionCode(electionCode)) {
			throw new IllegalStateException("Result already declared.");
		}

		Election election = electionRepo.findByElectionCode(electionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Election not found."));

		if (Boolean.TRUE.equals(election.getActive())) {
			throw new IllegalStateException("Election is still active.");
		}

		List<Object[]> result = voteRepo.getElectionResult(electionCode);

		if (result.isEmpty()) {
			throw new IllegalStateException("No votes found.");
		}

		Candidate winner = (Candidate) result.get(0)[0];

		long totalVotes = result.stream().mapToLong(r -> (Long) r[1]).sum();

		List<Map<String, Object>> snapshotData = new ArrayList<>();

		for (Object[] row : result) {

			Candidate candidate = (Candidate) row[0];

			Long votes = (Long) row[1];

			Map<String, Object> map = new LinkedHashMap<>();

			map.put("candidateCode", candidate.getCandidateCode());
			map.put("candidateName", candidate.getVoter().getName());
			map.put("partyName", candidate.getPartyName());
			map.put("votes", votes);

			snapshotData.add(map);
		}

		String snapshot;

		try {

			snapshot = objectMapper.writeValueAsString(snapshotData);

		} catch (Exception e) {

			throw new RuntimeException("Unable to generate snapshot.");
		}

		ElectionResult electionResult = ElectionResult.builder().electionCode(election.getElectionCode())
				.orgCode(election.getOrganization().getOrgCode()).totalVotes((int) totalVotes).snapshot(snapshot)
				.declaredAt(LocalDateTime.now()).build();

		resultRepo.save(electionResult);

		return ElectionResultResponse.builder().electionCode(election.getElectionCode())
				.electionName(election.getName()).winnerCandidateCode(winner.getCandidateCode())
				.winnerName(winner.getVoter().getName()).totalVotes(totalVotes)
				.declaredAt(electionResult.getDeclaredAt()).snapshot(snapshot).build();
	}

	@Override
	@Transactional(readOnly = true)
	public ElectionResultResponse getResult(String electionCode) {

		ElectionResult result = resultRepo.findByElectionCode(electionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Result not found."));

		Election election = electionRepo.findByElectionCode(electionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Election not found."));

		List<Object[]> voteResult = voteRepo.getElectionResult(electionCode);

		Candidate winner = voteResult.isEmpty() ? null : (Candidate) voteResult.get(0)[0];

		return mapToResponse(result, election, winner);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ElectionResultResponse> getOrganizationResults(String orgCode) {

		return resultRepo.findByOrgCodeOrderByDeclaredAtDesc(orgCode).stream().map(result -> {

			Election election = electionRepo.findByElectionCode(result.getElectionCode())
					.orElseThrow(() -> new ResourceNotFoundException("Election not found."));

			List<Object[]> voteResult = voteRepo.getElectionResult(result.getElectionCode());

			Candidate winner = voteResult.isEmpty() ? null : (Candidate) voteResult.get(0)[0];

			return mapToResponse(result, election, winner);

		}).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ElectionResultResponse> getAllResults() {

		List<ElectionResult> results = resultRepo.findAllOrderByDeclaredAtDesc();

		List<ElectionResultResponse> response = new ArrayList<>();

		for (ElectionResult result : results) {

			Election election = electionRepo.findByElectionCode(result.getElectionCode())
					.orElseThrow(() -> new ResourceNotFoundException("Election not found."));

			List<Object[]> voteResult = voteRepo.getElectionResult(result.getElectionCode());

			Candidate winner = null;

			if (!voteResult.isEmpty()) {
				winner = (Candidate) voteResult.get(0)[0];
			}

			response.add(mapToResponse(result, election, winner));
		}

		return response;
	}

	@Override
	public void deleteResult(String electionCode) {

		ElectionResult result = resultRepo.findByElectionCode(electionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Result not found."));

		resultRepo.delete(result);
	}

	/* ================= Helper ================= */

	private ElectionResultResponse mapToResponse(ElectionResult result, Election election, Candidate winner) {

		return ElectionResultResponse.builder().electionCode(result.getElectionCode()).electionName(election.getName())
				.winnerCandidateCode(winner == null ? null : winner.getCandidateCode())
				.winnerName(winner == null ? null : winner.getVoter().getName())
				.totalVotes(result.getTotalVotes().longValue()).declaredAt(result.getDeclaredAt())
				.snapshot(result.getSnapshot()).build();
	}

}