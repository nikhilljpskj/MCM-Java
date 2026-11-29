package com.mcm.controller;

import com.mcm.dto.CampaignResponse;
import com.mcm.dto.CampaignStatusUpdateRequest;
import com.mcm.dto.CreateCampaignRequest;
import com.mcm.dto.UpdateCampaignRequest;
import com.mcm.enums.CampaignStatus;
import com.mcm.service.CampaignService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * ==============================================================================
 * CampaignController (REST Controller)
 * ==============================================================================
 * Responsibility:
 * Exposes full CRUD REST endpoints for managing Mail Campaigns:
 *   - POST   /api/v1/campaigns        -> Create Campaign (201 Created)
 *   - GET    /api/v1/campaigns        -> List Campaigns (200 OK)
 *   - GET    /api/v1/campaigns/{id}   -> Get Campaign Details (200 OK / 404 Not Found)
 *   - PUT    /api/v1/campaigns/{id}   -> Update Campaign (200 OK)
 *   - PATCH  /api/v1/campaigns/{id}/status -> Change Status (200 OK)
 *   - DELETE /api/v1/campaigns/{id}   -> Delete Campaign (204 No Content)
 *
 * Annotations:
 * @RestController: Marks class as Spring REST endpoint controller.
 * @RequestMapping("/api/v1/campaigns"): Base URI for campaign resources.
 * @Valid: Triggers Jakarta Bean Validation on the request payload.
 * @RequestBody: Deserializes the incoming JSON body into the target DTO.
 * @PathVariable: Extracts dynamic URI parameters (e.g. {id}).
 * @RequestParam: Extracts optional query string parameters (e.g. ?status=DRAFT).
 */
@RestController
@RequestMapping("/api/v1/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    /**
     * Constructor Injection:
     * Injects the CampaignService bean. Decouples controller from storage mechanism.
     */
    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @PostMapping
    public ResponseEntity<CampaignResponse> createCampaign(@Valid @RequestBody CreateCampaignRequest request) {
        CampaignResponse created = campaignService.createCampaign(request);

        // Build standard Location header: /api/v1/campaigns/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<CampaignResponse>> getAllCampaigns(
            @RequestParam(required = false) CampaignStatus status) {
        List<CampaignResponse> campaigns = campaignService.getAllCampaigns(status);
        return ResponseEntity.ok(campaigns);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CampaignResponse> getCampaignById(@PathVariable Long id) {
        CampaignResponse campaign = campaignService.getCampaignById(id);
        return ResponseEntity.ok(campaign);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CampaignResponse> updateCampaign(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCampaignRequest request) {
        CampaignResponse updated = campaignService.updateCampaign(id, request);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CampaignResponse> updateCampaignStatus(
            @PathVariable Long id,
            @Valid @RequestBody CampaignStatusUpdateRequest request) {
        CampaignResponse updated = campaignService.updateCampaignStatus(id, request);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/template/docx")
    public ResponseEntity<CampaignResponse> uploadDocxTemplate(
            @PathVariable Long id,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        CampaignResponse updated = campaignService.uploadDocxTemplate(id, file);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCampaign(@PathVariable Long id) {
        campaignService.deleteCampaign(id);
        return ResponseEntity.noContent().build();
    }
}
