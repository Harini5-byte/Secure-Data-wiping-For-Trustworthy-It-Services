package com.svbec.wiping.dto;

import com.svbec.wiping.entity.DeviceStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeviceDTO {
    private Long id;
    @NotBlank private String serialNumber;
    @NotBlank private String deviceType;
    private String manufacturer;
    private String model;
    private Double capacityGb;
    private String location;
    private String assetOwner;
    private DeviceStatus status;
    private String registeredByUsername;
    private LocalDateTime createdDate;
}
