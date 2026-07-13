package com.svbec.wiping.repository;

import com.svbec.wiping.entity.SecureTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SecureTransactionRepository extends JpaRepository<SecureTransaction, Long> {
    Optional<SecureTransaction> findTopByOrderByTransactionIdDesc();
}
