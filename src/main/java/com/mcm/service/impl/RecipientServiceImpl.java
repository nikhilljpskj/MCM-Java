package com.mcm.service.impl;

import com.mcm.dto.RecipientResponse;
import com.mcm.dto.RecipientUploadResponse;
import com.mcm.entity.Campaign;
import com.mcm.entity.Recipient;
import com.mcm.enums.RecipientStatus;
import com.mcm.exception.ResourceNotFoundException;
import com.mcm.repository.CampaignRepository;
import com.mcm.repository.RecipientRepository;
import com.mcm.service.RecipientService;
import com.mcm.util.ExcelRecipientParser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;

@Service
@Transactional
public class RecipientServiceImpl implements RecipientService {

    private final RecipientRepository recipientRepository;
    private final CampaignRepository campaignRepository;
    private final ExcelRecipientParser excelRecipientParser;

    public RecipientServiceImpl(RecipientRepository recipientRepository,
                                CampaignRepository campaignRepository,
                                ExcelRecipientParser excelRecipientParser) {
        this.recipientRepository = recipientRepository;
        this.campaignRepository = campaignRepository;
        this.excelRecipientParser = excelRecipientParser;
    }

    @Override
    public RecipientUploadResponse uploadRecipients(Long campaignId, MultipartFile file) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found with ID: " + campaignId));

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty");
        }

        try (InputStream is = file.getInputStream()) {
            ExcelRecipientParser.ParseResult result = excelRecipientParser.parseRecipients(is, campaign);

            // Filter out recipients that already exist in DB for this campaign
            List<Recipient> toSave = new ArrayList<>();
            int existingDbDuplicates = 0;

            for (Recipient r : result.validRecipients()) {
                if (recipientRepository.findByCampaignIdAndEmail(campaignId, r.getEmail()).isPresent()) {
                    existingDbDuplicates++;
                } else {
                    toSave.add(r);
                }
            }

            recipientRepository.saveAll(toSave);

            return new RecipientUploadResponse(
                    campaignId,
                    result.totalRowsProcessed(),
                    toSave.size(),
                    result.duplicatesSkipped() + existingDbDuplicates,
                    result.invalidEmailsSkipped(),
                    "Successfully imported " + toSave.size() + " recipients."
            );
        } catch (Exception e) {
            throw new RuntimeException("Error processing recipient file: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RecipientResponse> getRecipientsByCampaign(Long campaignId, RecipientStatus status, Pageable pageable) {
        if (!campaignRepository.existsById(campaignId)) {
            throw new ResourceNotFoundException("Campaign not found with ID: " + campaignId);
        }

        Page<Recipient> page = (status == null)
                ? recipientRepository.findByCampaignId(campaignId, pageable)
                : recipientRepository.findByCampaignIdAndStatus(campaignId, status, pageable);

        return page.map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getRecipientStats(Long campaignId) {
        if (!campaignRepository.existsById(campaignId)) {
            throw new ResourceNotFoundException("Campaign not found with ID: " + campaignId);
        }

        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("TOTAL", recipientRepository.countByCampaignId(campaignId));
        stats.put("PENDING", recipientRepository.countByCampaignIdAndStatus(campaignId, RecipientStatus.PENDING));
        stats.put("QUEUED", recipientRepository.countByCampaignIdAndStatus(campaignId, RecipientStatus.QUEUED));
        stats.put("SENT", recipientRepository.countByCampaignIdAndStatus(campaignId, RecipientStatus.SENT));
        stats.put("FAILED", recipientRepository.countByCampaignIdAndStatus(campaignId, RecipientStatus.FAILED));
        stats.put("BOUNCED", recipientRepository.countByCampaignIdAndStatus(campaignId, RecipientStatus.BOUNCED));
        return stats;
    }

    @Override
    public void resetFailedRecipients(Long campaignId) {
        if (!campaignRepository.existsById(campaignId)) {
            throw new ResourceNotFoundException("Campaign not found with ID: " + campaignId);
        }
        recipientRepository.resetFailedRecipients(campaignId);
    }

    private RecipientResponse mapToResponse(Recipient r) {
        return new RecipientResponse(
                r.getId(),
                r.getCampaign().getId(),
                r.getEmail(),
                r.getFirstName(),
                r.getLastName(),
                r.getStatus(),
                r.getRetryCount(),
                r.getErrorMessage(),
                r.getSentAt(),
                r.getCreatedAt()
        );
    }
}
