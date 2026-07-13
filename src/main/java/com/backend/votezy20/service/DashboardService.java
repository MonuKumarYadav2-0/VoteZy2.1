package com.backend.votezy20.service;

import com.backend.votezy20.responseDTO.DashboardResponse;

public interface DashboardService {

    DashboardResponse getOrganizationDashboard(String orgCode);

    DashboardResponse getElectionDashboard(String electionCode);

}