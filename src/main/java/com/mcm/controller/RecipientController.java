package com.mcm.controller;

import com.mcm.dto.RecipientResponse;
import com.mcm.dto.RecipientUploadResponse;
import com.mcm.enums.RecipientStatus;
import com.mcm.service.RecipientService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/campaigns/{campaignId}/recipients")
public class RecipientController {

    private final RecipientService recipientService;

    public RecipientController(RecipientService recipientService) {
        this.recipientService = recipientService;
    }

    @PostMapping("/upload")
    public ResponseEntity<RecipientUploadResponse> uploadRecipients(
            @PathVariable Long campaignId,
            @RequestParam("file") MultipartFile file) {
        RecipientUploadResponse response = recipientService.uploadRecipients(campaignId, file);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<RecipientResponse>> getRecipients(
            @PathVariable Long campaignId,
            @RequestParam(required = false) RecipientStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        Sort sort = direction.equalsIgnoreCase("DESC")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Page<RecipientResponse> recipients = recipientService.getRecipientsByCampaign(
                campaignId, status, PageRequest.of(page, size, sort));
        return ResponseEntity.ok(recipients);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats(@PathVariable Long campaignId) {
        return ResponseEntity.ok(recipientService.getRecipientStats(campaignId));
    }

    @PostMapping("/retry-failed")
    public ResponseEntity<Map<String, String>> retryFailed(@PathVariable Long campaignId) {
        recipientService.resetFailedRecipients(campaignId);
        return ResponseEntity.ok(Map.of("message", "Failed recipients reset to PENDING successfully"));
    }
}
