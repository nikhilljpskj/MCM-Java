package com.mcm.service.impl;

import com.mcm.dto.CampaignResponse;
import com.mcm.dto.CampaignStatusUpdateRequest;
import com.mcm.dto.CreateCampaignRequest;
import com.mcm.dto.UpdateCampaignRequest;
import com.mcm.enums.CampaignStatus;
import com.mcm.exception.ResourceNotFoundException;
import com.mcm.service.CampaignService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * ==============================================================================
 * InMemoryCampaignServiceImpl
 * ==============================================================================
 * Responsibility:
 * High-performance, thread-safe in-memory implementation of CampaignService for Phase 2.
 *
 * Concurrency Concepts:
 * - ConcurrentHashMap: Thread-safe hash table that allows concurrent reads and segment-locked
 *   writes without synchronizing the entire map. Essential in Spring Boot because controllers
 *   execute across multi-threaded Tomcat request pools.
 * - AtomicLong: Thread-safe sequence generator that uses CPU-level CAS (Compare-And-Swap)
 *   operations to increment IDs without blocking threads.
 *
 * Annotations:
 * @Service: Specialization of @Component. Marks this class as a Spring-managed service bean.
 */
@Service
public class InMemoryCampaignServiceImpl implements CampaignService {

    private final Map<Long, CampaignResponse> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1000);

    @Override
    public CampaignResponse createCampaign(CreateCampaignRequest request) {
        Long id = idSequence.incrementAndGet();
        LocalDateTime now = LocalDateTime.now();

        CampaignResponse campaign = CampaignResponse.builder()
                .id(id)
                .name(request.getName())
                .subject(request.getSubject())
                .bodyHtml(request.getBodyHtml())
                .status(CampaignStatus.DRAFT)
                .batchSize(request.getBatchSize() != null ? request.getBatchSize() : 50)
                .pauseDurationSeconds(request.getPauseDurationSeconds() != null ? request.getPauseDurationSeconds() : 5)
                .totalRecipients(0)
                .sentRecipients(0)
                .failedRecipients(0)
                .scheduledAt(request.getScheduledAt())
                .createdAt(now)
                .updatedAt(now)
                .build();

        store.put(id, campaign);
        return campaign;
    }

    @Override
    public List<CampaignResponse> getAllCampaigns(CampaignStatus status) {
        if (status == null) {
            return List.copyOf(store.values());
        }
        return store.values().stream()
                .filter(c -> c.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public CampaignResponse getCampaignById(Long id) {
        CampaignResponse campaign = store.get(id);
        if (campaign == null) {
            throw new ResourceNotFoundException("Campaign", id);
        }
        return campaign;
    }

    @Override
    public CampaignResponse updateCampaign(Long id, UpdateCampaignRequest request) {
        CampaignResponse existing = getCampaignById(id);
        LocalDateTime now = LocalDateTime.now();

        CampaignResponse updated = CampaignResponse.builder()
                .id(existing.getId())
                .name(request.getName())
                .subject(request.getSubject())
                .bodyHtml(request.getBodyHtml() != null ? request.getBodyHtml() : existing.getBodyHtml())
                .status(existing.getStatus())
                .batchSize(request.getBatchSize() != null ? request.getBatchSize() : existing.getBatchSize())
                .pauseDurationSeconds(request.getPauseDurationSeconds() != null ? request.getPauseDurationSeconds() : existing.getPauseDurationSeconds())
                .totalRecipients(existing.getTotalRecipients())
                .sentRecipients(existing.getSentRecipients())
                .failedRecipients(existing.getFailedRecipients())
                .scheduledAt(request.getScheduledAt() != null ? request.getScheduledAt() : existing.getScheduledAt())
                .createdAt(existing.getCreatedAt())
                .updatedAt(now)
                .build();

        store.put(id, updated);
        return updated;
    }

    @Override
    public CampaignResponse updateCampaignStatus(Long id, CampaignStatusUpdateRequest request) {
        CampaignResponse existing = getCampaignById(id);
        LocalDateTime now = LocalDateTime.now();

        CampaignResponse updated = CampaignResponse.builder()
                .id(existing.getId())
                .name(existing.getName())
                .subject(existing.getSubject())
                .bodyHtml(existing.getBodyHtml())
                .status(request.getStatus())
                .batchSize(existing.getBatchSize())
                .pauseDurationSeconds(existing.getPauseDurationSeconds())
                .totalRecipients(existing.getTotalRecipients())
                .sentRecipients(existing.getSentRecipients())
                .failedRecipients(existing.getFailedRecipients())
                .scheduledAt(existing.getScheduledAt())
                .createdAt(existing.getCreatedAt())
                .updatedAt(now)
                .build();

        store.put(id, updated);
        return updated;
    }

    @Override
    public CampaignResponse uploadDocxTemplate(Long id, org.springframework.web.multipart.MultipartFile file) {
        CampaignResponse existing = getCampaignById(id);
        CampaignResponse updated = CampaignResponse.builder()
                .id(existing.getId())
                .name(existing.getName())
                .subject(existing.getSubject())
                .bodyHtml("<p>Extracted from DOCX: " + file.getOriginalFilename() + "</p>")
                .status(existing.getStatus())
                .batchSize(existing.getBatchSize())
                .pauseDurationSeconds(existing.getPauseDurationSeconds())
                .totalRecipients(existing.getTotalRecipients())
                .sentRecipients(existing.getSentRecipients())
                .failedRecipients(existing.getFailedRecipients())
                .scheduledAt(existing.getScheduledAt())
                .createdAt(existing.getCreatedAt())
                .updatedAt(java.time.LocalDateTime.now())
                .build();
        store.put(id, updated);
        return updated;
    }

    @Override
    public void deleteCampaign(Long id) {
        if (!store.containsKey(id)) {
            throw new ResourceNotFoundException("Campaign", id);
        }
        store.remove(id);
    }
}
