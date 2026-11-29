package com.mcm.service;

import com.mcm.entity.Attachment;
import com.mcm.entity.Campaign;
import com.mcm.entity.Recipient;

import java.util.List;

public interface EmailDeliveryService {
    boolean sendCampaignEmail(Campaign campaign, Recipient recipient, List<Attachment> attachments);
    void sendDirectEmail(String to, String subject, String bodyHtml);
}
