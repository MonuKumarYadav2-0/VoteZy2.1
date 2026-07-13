package com.backend.votezy20.service;

import java.util.Map;

import com.backend.votezy20.requestDTO.CastVoteRequest;

public interface VoteService {

	String castVote(String voterCode, CastVoteRequest request);
    Long getVoteCount(String electionCode);

    Long getCandidateVoteCount(String candidateCode);

    boolean hasVoted(String voterCode, String electionCode);
    
    Map<String, Long> getElectionResult(String electionCode);

	
}