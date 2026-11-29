package com.mcm.controller;

import com.mcm.dto.DashboardStatsResponse;
import com.mcm.service.CampaignService;
import com.mcm.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardViewController {

    private final DashboardService dashboardService;
    private final CampaignService campaignService;

    public DashboardViewController(DashboardService dashboardService, CampaignService campaignService) {
        this.dashboardService = dashboardService;
        this.campaignService = campaignService;
    }

    @GetMapping
    public String viewDashboard(Model model) {
        DashboardStatsResponse stats = dashboardService.getDashboardStats();
        model.addAttribute("stats", stats);
        model.addAttribute("campaigns", campaignService.getAllCampaigns(null));
        return "dashboard";
    }
}
