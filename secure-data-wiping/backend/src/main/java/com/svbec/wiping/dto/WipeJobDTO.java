package com.svbec.wiping.dto;

import com.svbec.wiping.entity.JobStatus;
import com.svbec.wiping.entity.WipeStandard;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WipeJobDTO {
    private Long id;
    @NotNull private Long deviceId;
    private String deviceSerialNumber;
    @NotNull private WipeStandard wipeStandard;
    private JobStatus status;
    private Integer passesCompleted;
    private String targetPath;
    private String preWipeHash;
    private String postWipeHash;
    private String supportingNotes;
    private String requestedByUsername;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdDate;
}
