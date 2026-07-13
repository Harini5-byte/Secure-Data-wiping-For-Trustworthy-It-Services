package com.svbec.wiping.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Tamper-evident audit ledger entry. Each entry hashes its own record data
 * together with the hash of the previous entry (hash chaining), so any
 * retroactive edit to an earlier record invalidates every subsequent hash.
 * This is a legitimate, simplified tamper-evidence mechanism, not a
 * distributed blockchain network.
 */
@Entity
@Table(name = "secure_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SecureTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wipe_job_id", nullable = false, unique = true)
    private WipeJob wipeJob;

    @Column(name = "previous_hash", length = 128)
    private String previousHash;

    @Column(name = "hash_value", nullable = false, length = 128)
    private String hashValue;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @PrePersist
    public void prePersist() {
        this.timestamp = LocalDateTime.now();
    }
}
