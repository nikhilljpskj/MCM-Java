package com.mcm.repository;

import com.mcm.entity.Recipient;
import com.mcm.enums.RecipientStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecipientRepository extends JpaRepository<Recipient, Long> {
    List<Recipient> findByCampaignId(Long campaignId);
    Page<Recipient> findByCampaignId(Long campaignId, Pageable pageable);
    Page<Recipient> findByCampaignIdAndStatus(Long campaignId, RecipientStatus status, Pageable pageable);
    List<Recipient> findByCampaignIdAndStatus(Long campaignId, RecipientStatus status);
    Optional<Recipient> findByCampaignIdAndEmail(Long campaignId, String email);
    long countByCampaignIdAndStatus(Long campaignId, RecipientStatus status);
    long countByCampaignId(Long campaignId);
    long countByStatus(RecipientStatus status);

    @Query("SELECT r.status, COUNT(r) FROM Recipient r WHERE r.campaign.id = :campaignId GROUP BY r.status")
    List<Object[]> countStatusSummaryByCampaignId(Long campaignId);

    @Modifying
    @Query("UPDATE Recipient r SET r.status = 'PENDING', r.retryCount = 0, r.errorMessage = NULL WHERE r.campaign.id = :campaignId AND r.status = 'FAILED'")
    int resetFailedRecipients(Long campaignId);
}
