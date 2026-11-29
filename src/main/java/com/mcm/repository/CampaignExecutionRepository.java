package com.mcm.repository;

import com.mcm.entity.CampaignExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CampaignExecutionRepository extends JpaRepository<CampaignExecution, Long> {
    List<CampaignExecution> findByCampaignId(Long campaignId);
    List<CampaignExecution> findByCampaignIdOrderByStartedAtDesc(Long campaignId);
}
