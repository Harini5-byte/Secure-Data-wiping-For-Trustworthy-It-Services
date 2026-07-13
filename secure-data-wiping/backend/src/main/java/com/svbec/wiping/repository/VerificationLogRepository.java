package com.svbec.wiping.repository;

import com.svbec.wiping.entity.VerificationLog;
import com.svbec.wiping.entity.WipeJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationLogRepository extends JpaRepository<VerificationLog, Long> {
    Optional<VerificationLog> findByWipeJob(WipeJob wipeJob);
}
