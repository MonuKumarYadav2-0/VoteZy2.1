package com.backend.votezy20.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.backend.votezy20.requestDTO.AddSingleVoterRequest;
import com.backend.votezy20.requestDTO.SetPasswordRequest;
import com.backend.votezy20.requestDTO.VoterLoginRequest;
import com.backend.votezy20.responseDTO.AuthResponse;
import com.backend.votezy20.responseDTO.VoterProfileResponse;

public interface VoterService {

	String uploadVoter(String electionCode, MultipartFile file);

	String addSingleVoter(String electionCode, AddSingleVoterRequest request);

	String setPassword(SetPasswordRequest request);

	AuthResponse voterLogin(VoterLoginRequest request);

	List<VoterProfileResponse> getAllVoters(String electionCode);

	Page<VoterProfileResponse> getPaginatedVoter(String electionCode, Pageable pageable);

	String toggleVoterStatus(String voterCode, String electionCode);

	VoterProfileResponse getVoter(String voterCode);

	void deleteVoter(String voterCode);
}
