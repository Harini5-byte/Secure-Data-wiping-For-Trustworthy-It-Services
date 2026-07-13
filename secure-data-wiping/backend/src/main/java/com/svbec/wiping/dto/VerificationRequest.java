package com.svbec.wiping.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class VerificationRequest {
    @NotBlank private String decision; // APPROVED / REJECTED
    private String remarks;
}
