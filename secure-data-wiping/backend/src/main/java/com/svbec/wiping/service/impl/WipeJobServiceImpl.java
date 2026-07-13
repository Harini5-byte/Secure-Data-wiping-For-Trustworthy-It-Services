package com.svbec.wiping.service.impl;

import com.svbec.wiping.dto.WipeJobDTO;
import com.svbec.wiping.entity.*;
import com.svbec.wiping.exception.BadRequestException;
import com.svbec.wiping.exception.ResourceNotFoundException;
import com.svbec.wiping.repository.DeviceRepository;
import com.svbec.wiping.repository.UserRepository;
import com.svbec.wiping.repository.WipeJobRepository;
import com.svbec.wiping.service.WipeJobService;
import com.svbec.wiping.util.SecureWipeEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WipeJobServiceImpl implements WipeJobService {

    private final WipeJobRepository wipeJobRepository;
    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;
    private final SecureWipeEngine wipeEngine;

    @Override
    public WipeJobDTO submitJob(WipeJobDTO dto, String username) {
        Device device = deviceRepository.findById(dto.getDeviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Device not found: " + dto.getDeviceId()));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        WipeJob job = WipeJob.builder()
                .device(device)
                .requestedBy(user)
                .wipeStandard(dto.getWipeStandard())
                .status(JobStatus.PENDING)
                .passesCompleted(0)
                .supportingNotes(dto.getSupportingNotes())
                .build();

        job = wipeJobRepository.save(job);

        device.setStatus(DeviceStatus.WIPE_IN_PROGRESS);
        deviceRepository.save(device);

        return toDto(job);
    }

    @Override
    public WipeJobDTO executeJob(Long jobId) {
        WipeJob job = wipeJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Wipe job not found: " + jobId));

        if (job.getStatus() != JobStatus.PENDING) {
            throw new BadRequestException("Job is not in PENDING state and cannot be (re)executed");
        }

        try {
            job.setStatus(JobStatus.IN_PROGRESS);
            job.setStartTime(LocalDateTime.now());
            wipeJobRepository.save(job);

            String relativeName = "job-" + job.getId() + "-" + UUID.randomUUID() + ".bin";
            Path target = wipeEngine.createDemoTargetFile(relativeName, 65536); // 64KB demo payload
            String preHash = wipeEngine.hashFile(target);

            int passes = wipeEngine.wipe(target, job.getWipeStandard());

            job.setTargetPath(relativeName);
            job.setPreWipeHash(preHash);
            job.setPostWipeHash("0".repeat(64)); // file no longer exists post-wipe: canonical zero-hash marker
            job.setPassesCompleted(passes);
            job.setStatus(JobStatus.COMPLETED);
            job.setEndTime(LocalDateTime.now());
            wipeJobRepository.save(job);

            Device device = job.getDevice();
            device.setStatus(DeviceStatus.WIPED);
            deviceRepository.save(device);

        } catch (Exception ex) {
            job.setStatus(JobStatus.FAILED);
            job.setEndTime(LocalDateTime.now());
            wipeJobRepository.save(job);
            throw new BadRequestException("Wipe execution failed: " + ex.getMessage());
        }

        return toDto(job);
    }

    @Override
    public WipeJobDTO getById(Long id) {
        return wipeJobRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Wipe job not found: " + id));
    }

    @Override
    public List<WipeJobDTO> getAll() {
        return wipeJobRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public List<WipeJobDTO> getByStatus(String status) {
        JobStatus js = JobStatus.valueOf(status.toUpperCase());
        return wipeJobRepository.findByStatus(js).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public List<WipeJobDTO> getMyJobs(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return wipeJobRepository.findByRequestedBy(user).stream().map(this::toDto).collect(Collectors.toList());
    }

    private WipeJobDTO toDto(WipeJob j) {
        return WipeJobDTO.builder()
                .id(j.getId())
                .deviceId(j.getDevice().getId())
                .deviceSerialNumber(j.getDevice().getSerialNumber())
                .wipeStandard(j.getWipeStandard())
                .status(j.getStatus())
                .passesCompleted(j.getPassesCompleted())
                .targetPath(j.getTargetPath())
                .preWipeHash(j.getPreWipeHash())
                .postWipeHash(j.getPostWipeHash())
                .supportingNotes(j.getSupportingNotes())
                .requestedByUsername(j.getRequestedBy().getUsername())
                .startTime(j.getStartTime())
                .endTime(j.getEndTime())
                .createdDate(j.getCreatedDate())
                .build();
    }
}
