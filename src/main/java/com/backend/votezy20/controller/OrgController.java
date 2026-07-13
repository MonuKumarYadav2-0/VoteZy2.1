package com.backend.votezy20.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.backend.votezy20.requestDTO.ChangePasswordRequest;
import com.backend.votezy20.requestDTO.OrgLoginRequest;
import com.backend.votezy20.requestDTO.OrgRegisterRequest;
import com.backend.votezy20.requestDTO.UpdateOrgProfileRequest;
import com.backend.votezy20.requestDTO.VerifyOtpRequest;
import com.backend.votezy20.responseDTO.ApiResponse;
import com.backend.votezy20.responseDTO.AuthResponse;
import com.backend.votezy20.responseDTO.OrgProfileResponse;
import com.backend.votezy20.service.OrgService;
import com.backend.votezy20.util.MessageConstants;
import com.backend.votezy20.util.ResponseUtil;
import com.backend.votezy20.util.SecurityUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/org")
@RequiredArgsConstructor
public class OrgController {

	private final OrgService orgService;

	@PostMapping("/register")
	public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody OrgRegisterRequest request) {

		return ResponseUtil.success(HttpStatus.CREATED, MessageConstants.REGISTER_SUCCESS,
				orgService.register(request));
	}

	@PostMapping("/verify_otp")
	public ResponseEntity<ApiResponse<Boolean>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {

		return ResponseUtil.success(MessageConstants.OTP_VERIFIED, orgService.verifyRegistrationOtp(request));
	}

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody OrgLoginRequest request) {

		return ResponseUtil.success(MessageConstants.LOGIN_SUCCESS, orgService.login(request));
	}

	@GetMapping("/profile")
	public ResponseEntity<ApiResponse<OrgProfileResponse>> getProfile() {

		return ResponseUtil.success(MessageConstants.PROFILE_FETCHED, orgService.getProfile(SecurityUtil.getOrgCode()));
	}

	@PutMapping("/profile")
	public ResponseEntity<ApiResponse<OrgProfileResponse>> updateProfile(
			@Valid @RequestBody UpdateOrgProfileRequest request) {

		return ResponseUtil.success(MessageConstants.PROFILE_UPDATED,
				orgService.updateProfile(SecurityUtil.getOrgCode(), request));
	}

	@PutMapping("/change-password")
	public ResponseEntity<ApiResponse<String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {

		request.setOrgCode(SecurityUtil.getOrgCode());

		return ResponseUtil.success(MessageConstants.PASSWORD_CHANGED, orgService.resetOrganizationPassword(request));
	}

}