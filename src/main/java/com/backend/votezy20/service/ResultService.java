package com.backend.votezy20.service;

import java.util.List;

import com.backend.votezy20.responseDTO.ElectionResultResponse;

public interface ResultService {
	 ElectionResultResponse declareResult(String electionCode);

	    ElectionResultResponse getResult(String electionCode);

	    List<ElectionResultResponse> getOrganizationResults(String orgCode);

	    List<ElectionResultResponse> getAllResults();

	    void deleteResult(String electionCode);
   
}