package com.backend.votezy20.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.backend.votezy20.requestDTO.EnrollCandidateRequest;
import com.backend.votezy20.responseDTO.ApiResponse;
import com.backend.votezy20.responseDTO.CandidateResponse;
import com.backend.votezy20.service.CandidateService;
import com.backend.votezy20.util.MessageConstants;
import com.backend.votezy20.util.ResponseUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/candidate")
@RequiredArgsConstructor
public class CandidateController {

	private final CandidateService candidateService;

	@PostMapping("/enroll")
	public ResponseEntity<ApiResponse<CandidateResponse>> enrollCandidate(
			@Valid @RequestBody EnrollCandidateRequest request) {

		return ResponseUtil.success(HttpStatus.CREATED, MessageConstants.CANDIDATE_ENROLLED,
				candidateService.enrollCandidate(request));
	}

	@GetMapping("/{candidateCode}")
	public ResponseEntity<ApiResponse<CandidateResponse>> getCandidate(@PathVariable String candidateCode) {

		return ResponseUtil.success(MessageConstants.CANDIDATE_FETCHED, candidateService.getCandidate(candidateCode));
	}

	@GetMapping("/election/{electionCode}")
	public ResponseEntity<ApiResponse<List<CandidateResponse>>> getCandidatesByElection(
			@PathVariable String electionCode) {

		return ResponseUtil.success(MessageConstants.CANDIDATE_LIST_FETCHED,
				candidateService.getCandidatesByElection(electionCode));
	}

	@DeleteMapping("/{candidateCode}")
	public ResponseEntity<ApiResponse<Void>> removeCandidate(@PathVariable String candidateCode) {

		candidateService.removeCandidate(candidateCode);

		return ResponseUtil.success(MessageConstants.CANDIDATE_REMOVED);
	}

}