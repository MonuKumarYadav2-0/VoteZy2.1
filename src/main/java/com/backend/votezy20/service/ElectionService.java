package com.backend.votezy20.service;

import java.util.List;

import com.backend.votezy20.requestDTO.CreateElectionRequest;
import com.backend.votezy20.requestDTO.UpdateElectionRequest;
import com.backend.votezy20.responseDTO.ElectionResponse;

public interface ElectionService {
    ElectionResponse getElectionByCode(String electionCode);

    String deleteElection(String orgCode,String electionCode);


    List<ElectionResponse> getAllElections(String orgCode);

    List<ElectionResponse> getActiveElections(String orgCode);

    List<ElectionResponse> getDeActiveElections(String orgCode);

    long countAll(String orgCode);

    long countActive(String orgCode);

    long countDeActive(String orgCode);

    List<ElectionResponse> getEligibleElections(String voterCode);

	ElectionResponse createElection(String orgCode, CreateElectionRequest request);

	String deActivateElection(String orgCode, String electionCode);

	ElectionResponse updateElection(String orgCode, String electionCode, UpdateElectionRequest request);
}