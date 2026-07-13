package com.backend.votezy20.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.backend.votezy20.responseDTO.ApiResponse;
import com.backend.votezy20.responseDTO.DashboardResponse;
import com.backend.votezy20.service.DashboardService;
import com.backend.votezy20.util.MessageConstants;
import com.backend.votezy20.util.ResponseUtil;
import com.backend.votezy20.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

	private final DashboardService dashboardService;

	@GetMapping("/organization")
	public ResponseEntity<ApiResponse<DashboardResponse>> getOrganizationDashboard() {

		return ResponseUtil.success(
				MessageConstants.ORGANIZATION_DASHBOARD_FETCHED,
				dashboardService.getOrganizationDashboard(
						SecurityUtil.getOrgCode()));
	}

	@GetMapping("/election/{electionCode}")
	public ResponseEntity<ApiResponse<DashboardResponse>> getElectionDashboard(
			@PathVariable String electionCode) {

		return ResponseUtil.success(
				MessageConstants.ELECTION_DASHBOARD_FETCHED,
				dashboardService.getElectionDashboard(electionCode));
	}

}