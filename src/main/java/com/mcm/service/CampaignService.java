package com.mcm.service;

import com.mcm.dto.CampaignResponse;
import com.mcm.dto.CampaignStatusUpdateRequest;
import com.mcm.dto.CreateCampaignRequest;
import com.mcm.dto.UpdateCampaignRequest;
import com.mcm.enums.CampaignStatus;

import java.util.List;

/**
 * ==============================================================================
 * CampaignService (Business Interface)
 * ==============================================================================
 * Responsibility:
 * Defines the contract for all campaign business operations.
 * Following the Dependency Inversion Principle (DIP from SOLID), controllers depend
 * on this interface rather than a concrete implementation class. This allows seamless
 * transition from our in-memory Phase 2 store to our Oracle JPA repository in Phase 3/4.
 */
public interface CampaignService {

    CampaignResponse createCampaign(CreateCampaignRequest request);

    List<CampaignResponse> getAllCampaigns(CampaignStatus status);

    CampaignResponse getCampaignById(Long id);

    CampaignResponse updateCampaign(Long id, UpdateCampaignRequest request);

    CampaignResponse updateCampaignStatus(Long id, CampaignStatusUpdateRequest request);

    CampaignResponse uploadDocxTemplate(Long id, org.springframework.web.multipart.MultipartFile file);

    void deleteCampaign(Long id);
}
