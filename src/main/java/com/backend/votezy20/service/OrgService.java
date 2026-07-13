package com.backend.votezy20.service;

import com.backend.votezy20.requestDTO.ChangePasswordRequest;
import com.backend.votezy20.requestDTO.OrgLoginRequest;
import com.backend.votezy20.requestDTO.OrgRegisterRequest;
import com.backend.votezy20.requestDTO.UpdateOrgProfileRequest;
import com.backend.votezy20.requestDTO.VerifyOtpRequest;
import com.backend.votezy20.responseDTO.AuthResponse;
import com.backend.votezy20.responseDTO.OrgProfileResponse;

public interface OrgService {

	public String register(OrgRegisterRequest request );
		
	public AuthResponse login(OrgLoginRequest request);
	
	public OrgProfileResponse getProfile(String orgCode);
	
	public OrgProfileResponse updateProfile(String orgCode,UpdateOrgProfileRequest request);
	
	Boolean verifyRegistrationOtp(VerifyOtpRequest request);

	String resetOrganizationPassword(ChangePasswordRequest request);
	
	
   
}