package com.svbec.wiping.service.impl;

import com.svbec.wiping.dto.VerificationRequest;
import com.svbec.wiping.dto.WipeJobDTO;
import com.svbec.wiping.entity.*;
import com.svbec.wiping.exception.BadRequestException;
import com.svbec.wiping.exception.ResourceNotFoundException;
import com.svbec.wiping.repository.*;
import com.svbec.wiping.service.VerificationService;
import com.svbec.wiping.util.HashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VerificationServiceImpl implements VerificationService {

    private final WipeJobRepository wipeJobRepository;
    private final VerificationLogRepository verificationLogRepository;
    private final SecureTransactionRepository secureTransactionRepository;
    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;

    @Override
    public List<WipeJobDTO> getPendingQueue() {
        return wipeJobRepository.findByStatus(JobStatus.COMPLETED).stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public WipeJobDTO verify(Long jobId, VerificationRequest request, String verifierUsername) {
        WipeJob job = wipeJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Wipe job not found: " + jobId));

        if (job.getStatus() != JobStatus.COMPLETED) {
            throw new BadRequestException("Only COMPLETED jobs can be verified");
        }

        User verifier = userRepository.findByUsername(verifierUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Verifier not found"));

        String decision = request.getDecision().toUpperCase();
        if (!decision.equals("APPROVED") && !decision.equals("REJECTED")) {
            throw new BadRequestException("Decision must be APPROVED or REJECTED");
        }

        VerificationLog log = VerificationLog.builder()
                .wipeJob(job)
                .verifiedBy(verifier)
                .decision(decision)
                .remarks(request.getRemarks())
                .build();
        verificationLogRepository.save(log);

        if (decision.equals("APPROVED")) {
            job.setStatus(JobStatus.VERIFIED);
            wipeJobRepository.save(job);

            anchorToLedger(job);
            issueCertificate(job);

            Device device = job.getDevice();
            device.setStatus(DeviceStatus.VERIFIED);
            deviceRepository.save(device);
        } else {
            job.setStatus(JobStatus.REJECTED);
            wipeJobRepository.save(job);
        }

        return toDto(job);
    }

    private void anchorToLedger(WipeJob job) {
        String previousHash = secureTransactionRepository.findTopByOrderByTransactionIdDesc()
                .map(SecureTransaction::getHashValue)
                .orElse("0".repeat(64));

        String payload = job.getId() + "|" + job.getDevice().getSerialNumber() + "|"
                + job.getWipeStandard() + "|" + job.getPreWipeHash() + "|" + job.getPostWipeHash()
                + "|" + previousHash;
        String hash = HashUtil.sha256(payload);

        SecureTransaction tx = SecureTransaction.builder()
                .wipeJob(job)
                .previousHash(previousHash)
                .hashValue(hash)
                .build();
        secureTransactionRepository.save(tx);
    }

    private void issueCertificate(WipeJob job) {
        Certificate cert = Certificate.builder()
                .certificateNumber("CERT-" + job.getId() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .wipeJob(job)
                .build();
        certificateRepository.save(cert);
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
