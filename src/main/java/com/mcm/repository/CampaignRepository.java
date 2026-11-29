package com.mcm.repository;

import com.mcm.entity.Campaign;
import com.mcm.enums.CampaignStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    List<Campaign> findByStatus(CampaignStatus status);

    @Query("SELECT c FROM Campaign c WHERE c.status = 'SCHEDULED' AND c.scheduledAt <= :now")
    List<Campaign> findEligibleScheduledCampaigns(LocalDateTime now);

    @Query("SELECT c FROM Campaign c WHERE c.status = 'RUNNING'")
    List<Campaign> findRunningCampaigns();

    long countByStatus(CampaignStatus status);
}
