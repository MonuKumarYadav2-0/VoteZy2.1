package com.backend.votezy20.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.votezy20.entitiy.Election;
import com.backend.votezy20.entitiy.Organization;
import com.backend.votezy20.exception.ResourceNotFoundException;
import com.backend.votezy20.repositories.ElectionRepository;
import com.backend.votezy20.repositories.OrgRepository;
import com.backend.votezy20.requestDTO.CreateElectionRequest;
import com.backend.votezy20.requestDTO.UpdateElectionRequest;
import com.backend.votezy20.responseDTO.ElectionResponse;
import com.backend.votezy20.service.ElectionService;
import com.backend.votezy20.util.CodeGenerator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ElectionServiceImpl implements ElectionService {

	private final ElectionRepository electionRepo;
	private final OrgRepository orgRepo;

	@Override
	public ElectionResponse createElection(String orgCode, CreateElectionRequest request) {

		Organization organization = getOrganizationByCode(orgCode);

		Election election = Election.builder().electionCode(CodeGenerator.generateElectionCode())
				.name(request.getName()).organization(organization).startedAt(request.getStartTime())
				.expiredAt(request.getEndTime()).active(false).build();

		Election savedElection = electionRepo.save(election);

		return mapToResponse(savedElection);
	}

	@Override
	@Transactional(readOnly = true)
	public ElectionResponse getElectionByCode(String electionCode) {

		Election election = getElectionByCodeInternal(electionCode);

		return mapToResponse(election);
	}

	@Override
	public ElectionResponse updateElection(String orgCode, String electionCode, UpdateElectionRequest request) {

		Election election = electionRepo.findByElectionCodeAndOrganization_OrgCode(electionCode, orgCode)
				.orElseThrow(() -> new ResourceNotFoundException("Election not found."));

		if (request.getName() != null && !request.getName().isBlank()) {
			election.setName(request.getName().trim());
		}

		if (request.getStartTime() != null) {
			election.setStartedAt(request.getStartTime());
		}

		if (request.getEndTime() != null) {
			election.setExpiredAt(request.getEndTime());
		}

		if (request.getStartTime() != null && request.getEndTime() != null
				&& request.getEndTime().isBefore(request.getStartTime())) {

			throw new IllegalArgumentException("End time must be after start time.");
		}

		if (request.getIsActive() != null) {
			election.setActive(request.getIsActive());
		}

		Election updatedElection = electionRepo.save(election);

		return mapToResponse(updatedElection);
	}

	@Override
	public String deleteElection(String orgCode, String electionCode) {

		Election election = electionRepo.findByElectionCodeAndOrganization_OrgCode(electionCode, orgCode)
				.orElseThrow(() -> new ResourceNotFoundException("Election not found."));

		if (election.getActive()) {
			throw new IllegalStateException("Active election cannot be deleted.");
		}

		electionRepo.delete(election);

		return "Election deleted successfully.";
	}

	@Override
	public String deActivateElection(String orgCode, String electionCode) {

		Election election = electionRepo.findByElectionCodeAndOrganization_OrgCode(electionCode, orgCode)
				.orElseThrow(() -> new ResourceNotFoundException("Election not found."));

		if (!election.getActive()) {
			throw new IllegalStateException("Election is already deactivated.");
		}

		election.setActive(false);

		electionRepo.save(election);

		return "Election deactivated successfully.";
	}

	@Override
	@Transactional(readOnly = true)
	public List<ElectionResponse> getAllElections(String orgCode) {

		return electionRepo.findByOrganization_OrgCode(orgCode).stream().map(this::mapToResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ElectionResponse> getActiveElections(String orgCode) {

		return electionRepo.findByOrganization_OrgCodeAndActive(orgCode, true).stream().map(this::mapToResponse)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ElectionResponse> getDeActiveElections(String orgCode) {

		return electionRepo.findByOrganization_OrgCodeAndActive(orgCode, false).stream().map(this::mapToResponse)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ElectionResponse> getEligibleElections(String voterCode) {

		return electionRepo.findByVoters_VoterCode(voterCode).stream().filter(Election::getActive)
				.map(this::mapToResponse).toList();
	}

	@Override
	public long countAll(String orgCode) {

		return electionRepo.countByOrganization_OrgCode(orgCode);
	}

	@Override
	public long countActive(String orgCode) {

		return electionRepo.countByOrganization_OrgCodeAndActive(orgCode, true);
	}

	@Override
	public long countDeActive(String orgCode) {

		return electionRepo.countByOrganization_OrgCodeAndActive(orgCode, false);
	}

	/* ===================== Helper Methods ===================== */

	private Organization getOrganizationByCode(String orgCode) {

		return orgRepo.findByOrgCode(orgCode)
				.orElseThrow(() -> new ResourceNotFoundException("Organization not found."));
	}

	private Election getElectionByCodeInternal(String electionCode) {

		return electionRepo.findByElectionCode(electionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Election not found."));
	}

	private ElectionResponse mapToResponse(Election election) {

		return ElectionResponse.builder().electionCode(election.getElectionCode()).name(election.getName())
				.startTime(election.getStartedAt()).endTime(election.getExpiredAt()).isActive(election.getActive())
				.orgCode(election.getOrganization().getOrgCode())
				.candidateCount(election.getCandidates() == null ? 0 : election.getCandidates().size())
				.voterCount(election.getVoters().size()).status(election.getStatus()).build();
	}

}