package com.svbec.wiping.repository;

import com.svbec.wiping.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    long count();
}
