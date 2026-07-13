package com.backend.votezy20.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.backend.votezy20.responseDTO.ApiResponse;
import com.backend.votezy20.responseDTO.CandidateAnalyticsResponse;
import com.backend.votezy20.service.AnalyticsService;
import com.backend.votezy20.util.MessageConstants;
import com.backend.votezy20.util.ResponseUtil;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

	private final AnalyticsService analyticsService;

	@GetMapping("/distribution/{electionCode}")
	public ResponseEntity<ApiResponse<Map<String, Long>>> getVoteDistribution(
			@PathVariable String electionCode) {

		return ResponseUtil.success(
				MessageConstants.VOTE_DISTRIBUTION_FETCHED,
				analyticsService.getVoteDistribution(electionCode));
	}

	@GetMapping("/percentage/{electionCode}")
	public ResponseEntity<ApiResponse<Double>> getVotingPercentage(
			@PathVariable String electionCode) {

		return ResponseUtil.success(
				MessageConstants.VOTING_PERCENTAGE_FETCHED,
				analyticsService.getVotingPercentage(electionCode));
	}

	@GetMapping("/leader/{electionCode}")
	public ResponseEntity<ApiResponse<CandidateAnalyticsResponse>> getLeadingCandidate(
			@PathVariable String electionCode) {

		return ResponseUtil.success(
				MessageConstants.LEADING_CANDIDATE_FETCHED,
				analyticsService.getLeadingCandidate(electionCode));
	}

	@GetMapping("/candidates/{electionCode}")
	public ResponseEntity<ApiResponse<List<CandidateAnalyticsResponse>>> getCandidateAnalytics(
			@PathVariable String electionCode) {

		return ResponseUtil.success(
				MessageConstants.CANDIDATE_ANALYTICS_FETCHED,
				analyticsService.getCandidateAnalytics(electionCode));
	}

}