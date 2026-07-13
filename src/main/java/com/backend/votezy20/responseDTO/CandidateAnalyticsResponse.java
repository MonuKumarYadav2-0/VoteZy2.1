package com.backend.votezy20.responseDTO;

import java.io.Serializable;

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
public class CandidateAnalyticsResponse implements Serializable {

	private static final long serialVersionUID = 1L;

	private String candidateCode;

	private String candidateName;

	private String partyName;
	
	private String electionCode;
	
	private String partySymbolUrl;

	private Long totalVotes;

	private Double votePercentage;

	private Integer rank;

	private Boolean winner;
	
	public Boolean active;
}