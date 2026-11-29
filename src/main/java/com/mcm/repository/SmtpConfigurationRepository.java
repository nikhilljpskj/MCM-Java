package com.mcm.repository;

import com.mcm.entity.SmtpConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SmtpConfigurationRepository extends JpaRepository<SmtpConfiguration, Long> {
    Optional<SmtpConfiguration> findByIsDefaultTrue();
}
