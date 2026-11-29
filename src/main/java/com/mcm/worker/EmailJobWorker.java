package com.mcm.worker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcm.config.RedisConfig;
import com.mcm.dto.EmailJobMessage;
import com.mcm.entity.Attachment;
import com.mcm.entity.Campaign;
import com.mcm.entity.Recipient;
import com.mcm.enums.CampaignStatus;
import com.mcm.queue.EmailJobProducer;
import com.mcm.repository.AttachmentRepository;
import com.mcm.repository.CampaignRepository;
import com.mcm.repository.RecipientRepository;
import com.mcm.service.EmailDeliveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Worker component that continuously polls email jobs from the Redis queue
 * (or fallback in-memory queue) and delivers emails using EmailDeliveryService.
 */
@Component
public class EmailJobWorker {

    private static final Logger log = LoggerFactory.getLogger(EmailJobWorker.class);

    private final RedisTemplate<String, Object> redisTemplate;
    private final EmailJobProducer emailJobProducer;
    private final EmailDeliveryService emailDeliveryService;
    private final CampaignRepository campaignRepository;
    private final RecipientRepository recipientRepository;
    private final AttachmentRepository attachmentRepository;
    private final ObjectMapper objectMapper;

    public EmailJobWorker(
            RedisTemplate<String, Object> redisTemplate,
            EmailJobProducer emailJobProducer,
            EmailDeliveryService emailDeliveryService,
            CampaignRepository campaignRepository,
            RecipientRepository recipientRepository,
            AttachmentRepository attachmentRepository,
            ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.emailJobProducer = emailJobProducer;
        this.emailDeliveryService = emailDeliveryService;
        this.campaignRepository = campaignRepository;
        this.recipientRepository = recipientRepository;
        this.attachmentRepository = attachmentRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Polls queue every 1 second.
     */
    @Scheduled(fixedDelay = 1000)
    public void processQueue() {
        EmailJobMessage job = fetchNextJob();
        if (job == null) {
            return;
        }

        try {
            Campaign campaign = campaignRepository.findById(job.campaignId()).orElse(null);
            Recipient recipient = recipientRepository.findById(job.recipientId()).orElse(null);

            if (campaign == null || recipient == null) {
                log.warn("Discarding orphan job: campaign={}, recipient={}", job.campaignId(), job.recipientId());
                return;
            }

            // Verify campaign is still in RUNNING state (abort if PAUSED or CANCELLED)
            if (campaign.getStatus() != CampaignStatus.RUNNING) {
                log.info("Campaign {} is no longer RUNNING (state={}). Skipping recipient {}.",
                        campaign.getId(), campaign.getStatus(), recipient.getEmail());
                return;
            }

            List<Attachment> attachments = attachmentRepository.findByCampaignId(campaign.getId());
            emailDeliveryService.sendCampaignEmail(campaign, recipient, attachments);

            // Honor pause duration configured on campaign (rate limiting)
            if (campaign.getPauseDurationSeconds() > 0) {
                try {
                    Thread.sleep(campaign.getPauseDurationSeconds() * 100L); // scaled delay
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }

        } catch (Exception e) {
            log.error("Unhandled error processing job for recipient {}: {}", job.recipientId(), e.getMessage(), e);
        }
    }

    private EmailJobMessage fetchNextJob() {
        try {
            Object raw = redisTemplate.opsForList().leftPop(RedisConfig.EMAIL_QUEUE_KEY);
            if (raw != null) {
                if (raw instanceof EmailJobMessage ejm) {
                    return ejm;
                }
                return objectMapper.convertValue(raw, EmailJobMessage.class);
            }
        } catch (Exception e) {
            // Redis might be offline; poll fallback in-memory queue
        }
        return emailJobProducer.pollFallback();
    }
}
