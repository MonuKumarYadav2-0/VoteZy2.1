package com.backend.votezy20.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.votezy20.entitiy.Election;
import com.backend.votezy20.entitiy.Organization;
import com.backend.votezy20.exception.ResourceNotFoundException;
import com.backend.votezy20.repositories.CandidateRepository;
import com.backend.votezy20.repositories.ElectionRepository;
import com.backend.votezy20.repositories.OrgRepository;
import com.backend.votezy20.repositories.VoteRepository;
import com.backend.votezy20.repositories.VoterRepository;
import com.backend.votezy20.responseDTO.CandidateAnalyticsResponse;
import com.backend.votezy20.responseDTO.DashboardResponse;
import com.backend.votezy20.service.AnalyticsService;
import com.backend.votezy20.service.DashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

	private final OrgRepository orgRepo;
	private final ElectionRepository electionRepo;
	private final VoterRepository voterRepo;
	private final CandidateRepository candidateRepo;
	private final VoteRepository voteRepo;
	private final AnalyticsService analyticsService;

	@Override
	public DashboardResponse getOrganizationDashboard(String orgCode) {

		Organization organization = orgRepo.findByOrgCode(orgCode)
				.orElseThrow(() ->
						new ResourceNotFoundException("Organization not found."));

		List<Election> elections =
				electionRepo.findByOrganization_OrgCode(orgCode);

		Election latestElection = null;

		if (!elections.isEmpty()) {
			latestElection = elections.get(elections.size() - 1);
		}

		CandidateAnalyticsResponse leader = null;

		Double votingPercentage = 0.0;

		if (latestElection != null) {

			leader = analyticsService.getLeadingCandidate(
					latestElection.getElectionCode());

			votingPercentage = analyticsService.getVotingPercentage(
					latestElection.getElectionCode());
		}

		return DashboardResponse.builder()
				.orgCode(orgCode)
				.organizationName(organization.getOrgName())

				.totalElections(
						electionRepo.countByOrganization_OrgCode(orgCode))

				.activeElections(
						electionRepo.countByOrganization_OrgCodeAndActive(
								orgCode,
								true))

				.completedElections(
						electionRepo.countByOrganization_OrgCode(orgCode)
								-
								electionRepo.countByOrganization_OrgCodeAndActive(
										orgCode,
										true))

				.totalVoters(
						voterRepo.countByElection_Organization_OrgCode(orgCode))

				.activeVoters(
						voterRepo.countByElection_Organization_OrgCodeAndIsActive(
								orgCode,
								true))

				.totalCandidates(
						candidateRepo.countByElection_Organization_OrgCode(
								orgCode))

				.totalVotes(
						voteRepo.countByElection_Organization_OrgCode(orgCode))

				.votingPercentage(votingPercentage)

				.latestElectionCode(
						latestElection == null
								? null
								: latestElection.getElectionCode())

				.latestElectionName(
						latestElection == null
								? null
								: latestElection.getName())

				.leadingCandidate(leader)

				.candidates(
						latestElection == null
								? List.of()
								: List.of(leader))

				.build();
	}
	
	@Override
	public DashboardResponse getElectionDashboard(String electionCode) {

		Election election = electionRepo.findByElectionCode(electionCode)
				.orElseThrow(() ->
						new ResourceNotFoundException("Election not found."));

		return DashboardResponse.builder()

				.orgCode(
						election.getOrganization().getOrgCode())

				.organizationName(
						election.getOrganization().getOrgName())

				.totalVoters(
						voterRepo.countByElection_ElectionCode(
								electionCode))

				.totalCandidates(
						candidateRepo.countByElection_ElectionCode(
								electionCode))

				.totalVotes(
						voteRepo.countByElection_ElectionCode(
								electionCode))

				.votingPercentage(
						analyticsService.getVotingPercentage(
								electionCode))

				.latestElectionCode(
						electionCode)

				.latestElectionName(
						election.getName())

				.leadingCandidate(
						analyticsService.getLeadingCandidate(
								electionCode))

				.candidates(
						List.of(
								analyticsService.getLeadingCandidate(
										electionCode)))

				.build();
	}
}