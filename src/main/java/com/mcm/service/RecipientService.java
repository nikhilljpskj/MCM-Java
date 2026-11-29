package com.mcm.service;

import com.mcm.dto.RecipientResponse;
import com.mcm.dto.RecipientUploadResponse;
import com.mcm.enums.RecipientStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface RecipientService {
    RecipientUploadResponse uploadRecipients(Long campaignId, MultipartFile file);
    Page<RecipientResponse> getRecipientsByCampaign(Long campaignId, RecipientStatus status, Pageable pageable);
    Map<String, Long> getRecipientStats(Long campaignId);
    void resetFailedRecipients(Long campaignId);
}
