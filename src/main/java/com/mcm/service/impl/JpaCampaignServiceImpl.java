package com.mcm.service.impl;

import com.mcm.dto.CampaignResponse;
import com.mcm.dto.CampaignStatusUpdateRequest;
import com.mcm.dto.CreateCampaignRequest;
import com.mcm.dto.UpdateCampaignRequest;
import com.mcm.entity.AuditLog;
import com.mcm.entity.Campaign;
import com.mcm.enums.CampaignStatus;
import com.mcm.enums.RecipientStatus;
import com.mcm.exception.ResourceNotFoundException;
import com.mcm.repository.AuditLogRepository;
import com.mcm.repository.CampaignRepository;
import com.mcm.repository.RecipientRepository;
import com.mcm.service.CampaignService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Primary
@Transactional
public class JpaCampaignServiceImpl implements CampaignService {

    private final CampaignRepository campaignRepository;
    private final RecipientRepository recipientRepository;
    private final AuditLogRepository auditLogRepository;
    private final com.mcm.util.DocxContentExtractor docxContentExtractor;

    public JpaCampaignServiceImpl(
            CampaignRepository campaignRepository,
            RecipientRepository recipientRepository,
            AuditLogRepository auditLogRepository,
            com.mcm.util.DocxContentExtractor docxContentExtractor) {
        this.campaignRepository = campaignRepository;
        this.recipientRepository = recipientRepository;
        this.auditLogRepository = auditLogRepository;
        this.docxContentExtractor = docxContentExtractor;
    }

    @Override
    public CampaignResponse createCampaign(CreateCampaignRequest request) {
        Campaign campaign = Campaign.builder()
                .name(request.getName())
                .subject(request.getSubject())
                .bodyHtml(request.getBodyHtml())
                .status(CampaignStatus.DRAFT)
                .batchSize(request.getBatchSize() != null ? request.getBatchSize() : 50)
                .pauseDurationSeconds(request.getPauseDurationSeconds() != null ? request.getPauseDurationSeconds() : 5)
                .scheduledAt(request.getScheduledAt())
                .build();

        Campaign saved = campaignRepository.save(campaign);

        // Audit Log
        recordAudit("CREATE", "CAMPAIGN", saved.getId(), "Created campaign: " + saved.getName());

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CampaignResponse> getAllCampaigns(CampaignStatus status) {
        List<Campaign> campaigns = (status == null)
                ? campaignRepository.findAll()
                : campaignRepository.findByStatus(status);

        return campaigns.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CampaignResponse getCampaignById(Long id) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", id));
        return mapToResponse(campaign);
    }

    @Override
    public CampaignResponse updateCampaign(Long id, UpdateCampaignRequest request) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", id));

        campaign.setName(request.getName());
        campaign.setSubject(request.getSubject());
        if (request.getBodyHtml() != null) {
            campaign.setBodyHtml(request.getBodyHtml());
        }
        if (request.getBatchSize() != null) {
            campaign.setBatchSize(request.getBatchSize());
        }
        if (request.getPauseDurationSeconds() != null) {
            campaign.setPauseDurationSeconds(request.getPauseDurationSeconds());
        }
        if (request.getScheduledAt() != null) {
            campaign.setScheduledAt(request.getScheduledAt());
        }

        Campaign updated = campaignRepository.save(campaign);
        recordAudit("UPDATE", "CAMPAIGN", updated.getId(), "Updated campaign details");
        return mapToResponse(updated);
    }

    @Override
    public CampaignResponse updateCampaignStatus(Long id, CampaignStatusUpdateRequest request) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", id));

        CampaignStatus oldStatus = campaign.getStatus();
        campaign.setStatus(request.getStatus());

        if (request.getStatus() == CampaignStatus.RUNNING && campaign.getStartedAt() == null) {
            campaign.setStartedAt(LocalDateTime.now());
        } else if (request.getStatus() == CampaignStatus.COMPLETED) {
            campaign.setCompletedAt(LocalDateTime.now());
        }

        Campaign updated = campaignRepository.save(campaign);
        recordAudit("STATUS_CHANGE", "CAMPAIGN", updated.getId(),
                String.format("Status changed from %s to %s. Reason: %s",
                        oldStatus, request.getStatus(), request.getReason()));

        return mapToResponse(updated);
    }

    @Override
    public CampaignResponse uploadDocxTemplate(Long id, org.springframework.web.multipart.MultipartFile file) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", id));

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded DOCX file is empty");
        }

        try (java.io.InputStream is = file.getInputStream()) {
            String extractedHtml = docxContentExtractor.extractToHtml(is);
            campaign.setBodyHtml(extractedHtml);
            Campaign saved = campaignRepository.save(campaign);
            recordAudit("UPDATE_TEMPLATE_DOCX", "CAMPAIGN", id, "Extracted HTML template from DOCX: " + file.getOriginalFilename());
            return mapToResponse(saved);
        } catch (Exception e) {
            throw new RuntimeException("Failed to process DOCX file: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteCampaign(Long id) {
        if (!campaignRepository.existsById(id)) {
            throw new ResourceNotFoundException("Campaign", id);
        }
        campaignRepository.deleteById(id);
        recordAudit("DELETE", "CAMPAIGN", id, "Deleted campaign ID: " + id);
    }

    private CampaignResponse mapToResponse(Campaign campaign) {
        long total = recipientRepository.countByCampaignId(campaign.getId());
        long sent = recipientRepository.countByCampaignIdAndStatus(campaign.getId(), RecipientStatus.SENT);
        long failed = recipientRepository.countByCampaignIdAndStatus(campaign.getId(), RecipientStatus.FAILED);

        return CampaignResponse.builder()
                .id(campaign.getId())
                .name(campaign.getName())
                .subject(campaign.getSubject())
                .bodyHtml(campaign.getBodyHtml())
                .status(campaign.getStatus())
                .batchSize(campaign.getBatchSize())
                .pauseDurationSeconds(campaign.getPauseDurationSeconds())
                .totalRecipients((int) total)
                .sentRecipients((int) sent)
                .failedRecipients((int) failed)
                .scheduledAt(campaign.getScheduledAt())
                .createdAt(campaign.getCreatedAt())
                .updatedAt(campaign.getUpdatedAt())
                .build();
    }

    private void recordAudit(String action, String entityName, Long entityId, String details) {
        AuditLog log = AuditLog.builder()
                .action(action)
                .entityName(entityName)
                .entityId(entityId)
                .details(details)
                .ipAddress("127.0.0.1")
                .build();
        auditLogRepository.save(log);
    }
}
