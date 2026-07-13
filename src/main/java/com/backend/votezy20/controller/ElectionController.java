package com.backend.votezy20.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.backend.votezy20.requestDTO.CreateElectionRequest;
import com.backend.votezy20.requestDTO.UpdateElectionRequest;
import com.backend.votezy20.responseDTO.ApiResponse;
import com.backend.votezy20.responseDTO.ElectionResponse;
import com.backend.votezy20.service.ElectionService;
import com.backend.votezy20.util.MessageConstants;
import com.backend.votezy20.util.ResponseUtil;
import com.backend.votezy20.util.SecurityUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/election")
@RequiredArgsConstructor
public class ElectionController {

	private final ElectionService electionService;

	@PostMapping
	public ResponseEntity<ApiResponse<ElectionResponse>> createElection(
			@Valid @RequestBody CreateElectionRequest request) {

		return ResponseUtil.success(HttpStatus.CREATED, MessageConstants.ELECTION_CREATED,
				electionService.createElection(SecurityUtil.getOrgCode(), request));
	}

	@GetMapping("/{electionCode}")
	public ResponseEntity<ApiResponse<ElectionResponse>> getElection(@PathVariable String electionCode) {

		return ResponseUtil.success(MessageConstants.ELECTION_FETCHED, electionService.getElectionByCode(electionCode));
	}

	@PutMapping("/{electionCode}")
	public ResponseEntity<ApiResponse<ElectionResponse>> updateElection(@PathVariable String electionCode,
			@Valid @RequestBody UpdateElectionRequest request) {

		return ResponseUtil.success(MessageConstants.ELECTION_UPDATED,
				electionService.updateElection(SecurityUtil.getOrgCode(), electionCode, request));
	}

	@DeleteMapping("/{electionCode}")
	public ResponseEntity<ApiResponse<String>> deleteElection(@PathVariable String electionCode) {

		return ResponseUtil.success(MessageConstants.ELECTION_DELETED,
				electionService.deleteElection(SecurityUtil.getOrgCode(), electionCode));
	}

	@PatchMapping("/{electionCode}/deactivate")
	public ResponseEntity<ApiResponse<String>> deactivateElection(@PathVariable String electionCode) {

		return ResponseUtil.success(MessageConstants.ELECTION_DEACTIVATED,
				electionService.deActivateElection(SecurityUtil.getOrgCode(), electionCode));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<ElectionResponse>>> getAllElections() {

		return ResponseUtil.success(MessageConstants.ELECTION_LIST_FETCHED,
				electionService.getAllElections(SecurityUtil.getOrgCode()));
	}

	@GetMapping("/active")
	public ResponseEntity<ApiResponse<List<ElectionResponse>>> getActiveElections() {

		return ResponseUtil.success(MessageConstants.ACTIVE_ELECTIONS_FETCHED,
				electionService.getActiveElections(SecurityUtil.getOrgCode()));
	}

	@GetMapping("/inactive")
	public ResponseEntity<ApiResponse<List<ElectionResponse>>> getInactiveElections() {

		return ResponseUtil.success(MessageConstants.INACTIVE_ELECTIONS_FETCHED,
				electionService.getDeActiveElections(SecurityUtil.getOrgCode()));
	}

	@GetMapping("/eligible")
	public ResponseEntity<ApiResponse<List<ElectionResponse>>> getEligibleElections() {

		return ResponseUtil.success(MessageConstants.ELIGIBLE_ELECTIONS_FETCHED,
				electionService.getEligibleElections(SecurityUtil.getVoterCode()));
	}

	@GetMapping("/count/all")
	public ResponseEntity<ApiResponse<Long>> countAll() {

		return ResponseUtil.success(MessageConstants.ELECTION_COUNT_FETCHED,
				electionService.countAll(SecurityUtil.getOrgCode()));
	}

	@GetMapping("/count/active")
	public ResponseEntity<ApiResponse<Long>> countActive() {

		return ResponseUtil.success(MessageConstants.ACTIVE_ELECTION_COUNT_FETCHED,
				electionService.countActive(SecurityUtil.getOrgCode()));
	}

	@GetMapping("/count/inactive")
	public ResponseEntity<ApiResponse<Long>> countInactive() {

		return ResponseUtil.success(MessageConstants.INACTIVE_ELECTION_COUNT_FETCHED,
				electionService.countDeActive(SecurityUtil.getOrgCode()));
	}

}