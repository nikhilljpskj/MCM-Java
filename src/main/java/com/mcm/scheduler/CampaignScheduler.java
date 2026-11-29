package com.mcm.scheduler;

import com.mcm.entity.Campaign;
import com.mcm.entity.CampaignExecution;
import com.mcm.entity.Recipient;
import com.mcm.enums.CampaignStatus;
import com.mcm.enums.ExecutionStatus;
import com.mcm.enums.RecipientStatus;
import com.mcm.queue.EmailJobProducer;
import com.mcm.repository.CampaignExecutionRepository;
import com.mcm.repository.CampaignRepository;
import com.mcm.repository.RecipientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
public class CampaignScheduler {

    private static final Logger log = LoggerFactory.getLogger(CampaignScheduler.class);

    private final CampaignRepository campaignRepository;
    private final RecipientRepository recipientRepository;
    private final CampaignExecutionRepository executionRepository;
    private final EmailJobProducer emailJobProducer;

    @Value("${app.scheduler.working-hours.enabled:false}")
    private boolean workingHoursEnabled;

    @Value("${app.scheduler.working-hours.start-hour:8}")
    private int startHour;

    @Value("${app.scheduler.working-hours.end-hour:20}")
    private int endHour;

    public CampaignScheduler(
            CampaignRepository campaignRepository,
            RecipientRepository recipientRepository,
            CampaignExecutionRepository executionRepository,
            EmailJobProducer emailJobProducer) {
        this.campaignRepository = campaignRepository;
        this.recipientRepository = recipientRepository;
        this.executionRepository = executionRepository;
        this.emailJobProducer = emailJobProducer;
    }

    /**
     * Checks every 5 seconds for scheduled campaigns and processes active batches.
     */
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void runCampaignCycle() {
        if (workingHoursEnabled && !isWithinWorkingHours()) {
            log.debug("Current time outside working hours ({} to {}). Skipping campaign dispatch cycle.",
                    startHour, endHour);
            return;
        }

        // 1. Promote eligible SCHEDULED campaigns to RUNNING
        activateScheduledCampaigns();

        // 2. Dispatch batches for all RUNNING campaigns
        dispatchRunningCampaignBatches();
    }

    private void activateScheduledCampaigns() {
        List<Campaign> scheduled = campaignRepository.findByStatus(CampaignStatus.SCHEDULED);
        LocalDateTime now = LocalDateTime.now();

        for (Campaign c : scheduled) {
            if (c.getScheduledAt() == null || !c.getScheduledAt().isAfter(now)) {
                log.info("Triggering scheduled campaign '{}' (ID: {})", c.getName(), c.getId());
                c.setStatus(CampaignStatus.RUNNING);
                campaignRepository.save(c);

                // Initialize an execution record
                long totalRecipients = recipientRepository.countByCampaignId(c.getId());
                CampaignExecution execution = CampaignExecution.builder()
                        .campaign(c)
                        .status(ExecutionStatus.STARTED)
                        .totalRecipients((int) totalRecipients)
                        .startedAt(now)
                        .build();
                executionRepository.save(execution);
            }
        }
    }

    private void dispatchRunningCampaignBatches() {
        List<Campaign> running = campaignRepository.findByStatus(CampaignStatus.RUNNING);

        for (Campaign c : running) {
            int batchSize = c.getBatchSize() > 0 ? c.getBatchSize() : 50;

            // Fetch next batch of PENDING recipients
            List<Recipient> pendingBatch = recipientRepository.findByCampaignIdAndStatus(
                    c.getId(),
                    RecipientStatus.PENDING,
                    PageRequest.of(0, batchSize)
            ).getContent();

            if (pendingBatch.isEmpty()) {
                // Check if any recipients are still QUEUED
                long queuedCount = recipientRepository.countByCampaignIdAndStatus(c.getId(), RecipientStatus.QUEUED);
                if (queuedCount == 0) {
                    // Campaign has finished sending all recipients!
                    log.info("Campaign '{}' (ID: {}) has completed all recipient deliveries.", c.getName(), c.getId());
                    c.setStatus(CampaignStatus.COMPLETED);
                    campaignRepository.save(c);

                    // Mark latest execution completed
                    List<CampaignExecution> execs = executionRepository.findByCampaignId(c.getId());
                    if (!execs.isEmpty()) {
                        CampaignExecution latest = execs.get(execs.size() - 1);
                        latest.setStatus(ExecutionStatus.COMPLETED);
                        latest.setEndedAt(LocalDateTime.now());
                        long sent = recipientRepository.countByCampaignIdAndStatus(c.getId(), RecipientStatus.SENT);
                        long failed = recipientRepository.countByCampaignIdAndStatus(c.getId(), RecipientStatus.FAILED);
                        latest.setSuccessCount((int) sent);
                        latest.setFailureCount((int) failed);
                        latest.setProcessedCount((int) (sent + failed));
                        executionRepository.save(latest);
                    }
                }
                continue;
            }

            // Mark batch as QUEUED and push each to the Redis queue
            for (Recipient r : pendingBatch) {
                r.setStatus(RecipientStatus.QUEUED);
                recipientRepository.save(r);
                emailJobProducer.enqueueJob(c.getId(), r.getId());
            }

            log.info("Enqueued batch of {} recipients for Campaign ID: {}", pendingBatch.size(), c.getId());
        }
    }

    private boolean isWithinWorkingHours() {
        LocalTime now = LocalTime.now();
        LocalTime start = LocalTime.of(startHour, 0);
        LocalTime end = LocalTime.of(endHour, 0);
        return !now.isBefore(start) && now.isBefore(end);
    }
}
