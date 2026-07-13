package com.svbec.wiping.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "certificates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "certificate_number", nullable = false, unique = true, length = 60)
    private String certificateNumber;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wipe_job_id", nullable = false, unique = true)
    private WipeJob wipeJob;

    @Column(name = "issue_date", updatable = false)
    private LocalDateTime issueDate;

    @Column(name = "pdf_path", length = 500)
    private String pdfPath;

    @PrePersist
    public void prePersist() {
        this.issueDate = LocalDateTime.now();
    }
}
