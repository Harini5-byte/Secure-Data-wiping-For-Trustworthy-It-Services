package com.svbec.wiping.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "verification_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wipe_job_id", nullable = false, unique = true)
    private WipeJob wipeJob;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "verified_by", nullable = false)
    private User verifiedBy;

    @Column(nullable = false, length = 20)
    private String decision; // APPROVED / REJECTED

    @Column(length = 1000)
    private String remarks;

    @Column(name = "verified_date", updatable = false)
    private LocalDateTime verifiedDate;

    @PrePersist
    public void prePersist() {
        this.verifiedDate = LocalDateTime.now();
    }
}
