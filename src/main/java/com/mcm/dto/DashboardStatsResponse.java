package com.mcm.dto;

public record DashboardStatsResponse(
        long totalCampaigns,
        long activeCampaigns,
        long completedCampaigns,
        long failedCampaigns,
        long totalRecipients,
        long sentEmails,
        long failedEmails,
        long pendingEmails,
        double deliveryRatePercentage
) {}
