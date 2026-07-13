package com.backend.votezy20.service;

import java.util.List;

import com.backend.votezy20.requestDTO.EnrollCandidateRequest;
import com.backend.votezy20.responseDTO.CandidateResponse;

public interface CandidateService {

    CandidateResponse enrollCandidate(EnrollCandidateRequest request);

    List<CandidateResponse> getCandidatesByElection(String electionCode);

    CandidateResponse getCandidate(String candidateCode);

    void removeCandidate(String candidateCode);
}