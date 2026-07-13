package com.backend.votezy20.service;

import java.util.List;
import java.util.Map;

import com.backend.votezy20.responseDTO.CandidateAnalyticsResponse;

public interface AnalyticsService {

    Map<String, Long> getVoteDistribution(String electionCode);

    Double getVotingPercentage(String electionCode);

    CandidateAnalyticsResponse getLeadingCandidate(String electionCode);

    List<CandidateAnalyticsResponse> getCandidateAnalytics(String electionCode);
}