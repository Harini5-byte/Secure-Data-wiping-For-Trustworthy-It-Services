package com.svbec.wiping.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CertificateDTO {
    private Long id;
    private String certificateNumber;
    private Long wipeJobId;
    private String deviceSerialNumber;
    private String wipeStandard;
    private String verifierUsername;
    private String hashValue;
    private LocalDateTime issueDate;
}
