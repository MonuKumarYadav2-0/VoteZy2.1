package com.backend.votezy20.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.backend.votezy20.requestDTO.AddSingleVoterRequest;
import com.backend.votezy20.requestDTO.SetPasswordRequest;
import com.backend.votezy20.requestDTO.VoterLoginRequest;
import com.backend.votezy20.responseDTO.ApiResponse;
import com.backend.votezy20.responseDTO.AuthResponse;
import com.backend.votezy20.responseDTO.VoterProfileResponse;
import com.backend.votezy20.service.VoterService;
import com.backend.votezy20.util.MessageConstants;
import com.backend.votezy20.util.ResponseUtil;
import com.backend.votezy20.util.SecurityUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/voter")
@RequiredArgsConstructor
public class VoterController {

	private final VoterService voterService;

	@PostMapping("/upload/{electionCode}")
	public ResponseEntity<ApiResponse<String>> uploadVoter(@PathVariable String electionCode,
			@RequestParam("file") MultipartFile file) {

		return ResponseUtil.success(HttpStatus.CREATED, MessageConstants.VOTERS_UPLOADED,
				voterService.uploadVoter(electionCode, file));
	}

	@PostMapping("/{electionCode}")
	public ResponseEntity<ApiResponse<String>> addSingleVoter(@PathVariable String electionCode,
			@Valid @RequestBody AddSingleVoterRequest request) {

		return ResponseUtil.success(HttpStatus.CREATED, MessageConstants.VOTER_ADDED,
				voterService.addSingleVoter(electionCode, request));
	}

	@PostMapping("/set-password")
	public ResponseEntity<ApiResponse<String>> setPassword(@Valid @RequestBody SetPasswordRequest request) {

		return ResponseUtil.success(MessageConstants.PASSWORD_SET, voterService.setPassword(request));
	}

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody VoterLoginRequest request) {

		return ResponseUtil.success(MessageConstants.LOGIN_SUCCESS, voterService.voterLogin(request));
	}

	@GetMapping("/{electionCode}")
	public ResponseEntity<ApiResponse<List<VoterProfileResponse>>> getAllVoters(@PathVariable String electionCode) {

		return ResponseUtil.success(MessageConstants.VOTERS_FETCHED, voterService.getAllVoters(electionCode));
	}

	@GetMapping("/{electionCode}/page")
	public ResponseEntity<ApiResponse<Page<VoterProfileResponse>>> getPaginatedVoter(@PathVariable String electionCode,
			Pageable pageable) {

		return ResponseUtil.success(MessageConstants.VOTERS_FETCHED,
				voterService.getPaginatedVoter(electionCode, pageable));
	}

	@PatchMapping("/{electionCode}/{voterCode}/status")
	public ResponseEntity<ApiResponse<String>> toggleStatus(@PathVariable String electionCode,
			@PathVariable String voterCode) {

		return ResponseUtil.success(MessageConstants.VOTER_STATUS_UPDATED,
				voterService.toggleVoterStatus(voterCode, electionCode));
	}

	@GetMapping("/profile")
	public ResponseEntity<ApiResponse<VoterProfileResponse>> getProfile() {

		return ResponseUtil.success(MessageConstants.VOTER_FETCHED, voterService.getVoter(SecurityUtil.getVoterCode()));
	}

	@DeleteMapping("/{voterCode}")
	public ResponseEntity<ApiResponse<Void>> deleteVoter(@PathVariable String voterCode) {

		voterService.deleteVoter(voterCode);

		return ResponseUtil.success(MessageConstants.VOTER_DELETED);
	}

}