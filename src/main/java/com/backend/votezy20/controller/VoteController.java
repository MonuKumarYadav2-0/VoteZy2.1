package com.backend.votezy20.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.backend.votezy20.requestDTO.CastVoteRequest;
import com.backend.votezy20.responseDTO.ApiResponse;
import com.backend.votezy20.service.VoteService;
import com.backend.votezy20.util.MessageConstants;
import com.backend.votezy20.util.ResponseUtil;
import com.backend.votezy20.util.SecurityUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/vote")
@RequiredArgsConstructor
@Validated
public class VoteController {

	private final VoteService voteService;

	@PostMapping
	public ResponseEntity<ApiResponse<String>> castVote(@Valid @RequestBody CastVoteRequest request) {

		return ResponseUtil.success(MessageConstants.VOTE_CASTED,
				voteService.castVote(SecurityUtil.getVoterCode(), request));
	}

	@GetMapping("/count/{electionCode}")
	public ResponseEntity<ApiResponse<Long>> getVoteCount(@PathVariable String electionCode) {

		return ResponseUtil.success(MessageConstants.VOTE_COUNT_FETCHED, voteService.getVoteCount(electionCode));
	}

	@GetMapping("/candidate/{candidateCode}")
	public ResponseEntity<ApiResponse<Long>> getCandidateVoteCount(@PathVariable String candidateCode) {

		return ResponseUtil.success(MessageConstants.CANDIDATE_VOTE_COUNT_FETCHED,
				voteService.getCandidateVoteCount(candidateCode));
	}

	@GetMapping("/status/{electionCode}")
	public ResponseEntity<ApiResponse<Boolean>> hasVoted(@PathVariable String electionCode) {

		return ResponseUtil.success(MessageConstants.VOTE_STATUS_FETCHED,
				voteService.hasVoted(SecurityUtil.getVoterCode(), electionCode));
	}

	@GetMapping("/result/{electionCode}")
	public ResponseEntity<ApiResponse<Map<String, Long>>> getElectionResult(@PathVariable String electionCode) {

		return ResponseUtil.success(MessageConstants.ELECTION_RESULT_FETCHED,
				voteService.getElectionResult(electionCode));
	}

}