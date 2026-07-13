package com.backend.votezy20.responseDTO;

import java.io.Serializable;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /* Organization */
    private String orgCode;
    private String organizationName;

    /* Overall Statistics */
    private Long totalElections;
    private Long activeElections;
    private Long completedElections;

    private Long totalVoters;
    private Long activeVoters;

    private Long totalCandidates;

    private Long totalVotes;

    /* Participation */
    private Double votingPercentage;

    /* Latest Election */
    private String latestElectionCode;
    private String latestElectionName;

    /* Current Leader */
    private CandidateAnalyticsResponse leadingCandidate;

    /* Candidate Analytics */
    private List<CandidateAnalyticsResponse> candidates;
}