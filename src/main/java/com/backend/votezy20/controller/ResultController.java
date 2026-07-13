package com.backend.votezy20.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.backend.votezy20.responseDTO.ApiResponse;
import com.backend.votezy20.responseDTO.ElectionResultResponse;
import com.backend.votezy20.service.ResultService;
import com.backend.votezy20.util.MessageConstants;
import com.backend.votezy20.util.ResponseUtil;
import com.backend.votezy20.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/result")
@RequiredArgsConstructor
public class ResultController {

	private final ResultService resultService;

	@PostMapping("/{electionCode}")
	public ResponseEntity<ApiResponse<ElectionResultResponse>> declareResult(
			@PathVariable String electionCode) {

		return ResponseUtil.success(
				HttpStatus.CREATED,
				MessageConstants.RESULT_DECLARED,
				resultService.declareResult(electionCode));
	}

	@GetMapping("/{electionCode}")
	public ResponseEntity<ApiResponse<ElectionResultResponse>> getResult(
			@PathVariable String electionCode) {

		return ResponseUtil.success(
				MessageConstants.RESULT_FETCHED,
				resultService.getResult(electionCode));
	}

	@GetMapping("/organization")
	public ResponseEntity<ApiResponse<List<ElectionResultResponse>>> getOrganizationResults() {

		return ResponseUtil.success(
				MessageConstants.ORGANIZATION_RESULTS_FETCHED,
				resultService.getOrganizationResults(SecurityUtil.getOrgCode()));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<ElectionResultResponse>>> getAllResults() {

		return ResponseUtil.success(
				MessageConstants.ALL_RESULTS_FETCHED,
				resultService.getAllResults());
	}

	@DeleteMapping("/{electionCode}")
	public ResponseEntity<ApiResponse<Void>> deleteResult(
			@PathVariable String electionCode) {

		resultService.deleteResult(electionCode);

		return ResponseUtil.success(
				MessageConstants.RESULT_DELETED);
	}
}