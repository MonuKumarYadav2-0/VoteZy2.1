package com.backend.votezy20.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.votezy20.entitiy.Election;
import com.backend.votezy20.repositories.ElectionRepository;
import com.backend.votezy20.util.ElectionStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ElectionScheduler {

	private final ElectionRepository electionRepository;

	@Transactional
	@Scheduled(fixedDelay = 300000000) // every 30 seconds
	public void updateElectionStatus() {

		LocalDateTime now = LocalDateTime.now();

		// Activate Elections
		List<Election> pendingElections = electionRepository
				.findByStatusAndStartedAtLessThanEqual(ElectionStatus.PENDING, now);

		for (Election election : pendingElections) {
			election.setStatus(ElectionStatus.ACTIVE);
			election.setActive(true);
			log.info("Election {} Activated", election.getElectionCode());
		}

		// Complete Elections
		List<Election> activeElections = electionRepository.findByStatusAndExpiredAtLessThanEqual(ElectionStatus.ACTIVE,
				now);

		for (Election election : activeElections) {
			election.setStatus(ElectionStatus.COMPLETED);
			log.info("Election {} Completed", election.getElectionCode());
		}

		electionRepository.saveAll(pendingElections);
		electionRepository.saveAll(activeElections);
	}
}