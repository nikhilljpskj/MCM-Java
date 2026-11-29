package com.mcm.service.impl;

import com.mcm.dto.DashboardStatsResponse;
import com.mcm.enums.CampaignStatus;
import com.mcm.enums.RecipientStatus;
import com.mcm.repository.CampaignRepository;
import com.mcm.repository.RecipientRepository;
import com.mcm.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final CampaignRepository campaignRepository;
    private final RecipientRepository recipientRepository;

    public DashboardServiceImpl(
            CampaignRepository campaignRepository,
            RecipientRepository recipientRepository) {
        this.campaignRepository = campaignRepository;
        this.recipientRepository = recipientRepository;
    }

    @Override
    public DashboardStatsResponse getDashboardStats() {
        long totalCampaigns = campaignRepository.count();
        long activeCampaigns = campaignRepository.countByStatus(CampaignStatus.RUNNING);
        long completedCampaigns = campaignRepository.countByStatus(CampaignStatus.COMPLETED);
        long failedCampaigns = campaignRepository.countByStatus(CampaignStatus.CANCELLED);

        long totalRecipients = recipientRepository.count();
        long sentEmails = recipientRepository.countByStatus(RecipientStatus.SENT);
        long failedEmails = recipientRepository.countByStatus(RecipientStatus.FAILED);
        long pendingEmails = recipientRepository.countByStatus(RecipientStatus.PENDING);

        double deliveryRate = totalRecipients > 0
                ? ((double) sentEmails / totalRecipients) * 100.0
                : 0.0;

        return new DashboardStatsResponse(
                totalCampaigns,
                activeCampaigns,
                completedCampaigns,
                failedCampaigns,
                totalRecipients,
                sentEmails,
                failedEmails,
                pendingEmails,
                Math.round(deliveryRate * 10.0) / 10.0
        );
    }
}
