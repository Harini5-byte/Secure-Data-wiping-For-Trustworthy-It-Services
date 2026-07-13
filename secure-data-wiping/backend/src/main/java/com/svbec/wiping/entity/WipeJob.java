package com.svbec.wiping.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "wipe_jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WipeJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_by", nullable = false)
    private User requestedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "wipe_standard", nullable = false, length = 30)
    private WipeStandard wipeStandard;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private JobStatus status = JobStatus.PENDING;

    @Column(name = "passes_completed")
    @Builder.Default
    private Integer passesCompleted = 0;

    @Column(name = "target_path", length = 500)
    private String targetPath; // sandboxed file/folder target for the demo wipe engine

    @Column(name = "pre_wipe_hash", length = 128)
    private String preWipeHash;

    @Column(name = "post_wipe_hash", length = 128)
    private String postWipeHash;

    @Column(name = "supporting_notes", length = 1000)
    private String supportingNotes;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    @PrePersist
    public void prePersist() {
        this.createdDate = LocalDateTime.now();
    }
}
