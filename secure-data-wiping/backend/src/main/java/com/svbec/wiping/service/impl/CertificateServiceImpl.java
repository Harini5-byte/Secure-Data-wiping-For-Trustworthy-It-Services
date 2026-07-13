package com.svbec.wiping.service.impl;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.svbec.wiping.dto.CertificateDTO;
import com.svbec.wiping.entity.Certificate;
import com.svbec.wiping.entity.SecureTransaction;
import com.svbec.wiping.exception.ResourceNotFoundException;
import com.svbec.wiping.repository.CertificateRepository;
import com.svbec.wiping.repository.SecureTransactionRepository;
import com.svbec.wiping.repository.VerificationLogRepository;
import com.svbec.wiping.service.CertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final SecureTransactionRepository secureTransactionRepository;
    private final VerificationLogRepository verificationLogRepository;

    @Override
    public List<CertificateDTO> getAll() {
        return certificateRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public CertificateDTO getByJobId(Long jobId) {
        return certificateRepository.findAll().stream()
                .filter(c -> c.getWipeJob().getId().equals(jobId))
                .findFirst()
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("No certificate found for job: " + jobId));
    }

    @Override
    public byte[] generatePdf(Long certificateId) {
        Certificate cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found: " + certificateId));

        SecureTransaction tx = secureTransactionRepository.findAll().stream()
                .filter(t -> t.getWipeJob().getId().equals(cert.getWipeJob().getId()))
                .findFirst().orElse(null);

        String verifierName = verificationLogRepository.findByWipeJob(cert.getWipeJob())
                .map(v -> v.getVerifiedBy().getFullName())
                .orElse("N/A");

        String html = buildHtml(cert, tx, verifierName);

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.useFastMode();
        builder.withHtmlContent(html, null);
        builder.toStream(os);
        try {
            builder.run();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate certificate PDF", e);
        }
        return os.toByteArray();
    }

    private String buildHtml(Certificate cert, SecureTransaction tx, String verifierName) {
        var job = cert.getWipeJob();
        var device = job.getDevice();
        return """
            <html><head><style>
              body { font-family: sans-serif; padding: 40px; }
              h1 { color: #1a3d5c; border-bottom: 3px solid #1a3d5c; padding-bottom: 10px; }
              table { width: 100%%; border-collapse: collapse; margin-top: 20px; }
              td { padding: 8px; border: 1px solid #ccc; }
              td.label { font-weight: bold; background: #f2f5f7; width: 35%%; }
              .hash { font-family: monospace; font-size: 11px; word-break: break-all; }
              .footer { margin-top: 40px; font-size: 11px; color: #666; }
            </style></head><body>
              <h1>Certificate of Data Erasure</h1>
              <p>Certificate Number: <strong>%s</strong></p>
              <table>
                <tr><td class="label">Device Serial Number</td><td>%s</td></tr>
                <tr><td class="label">Device Type</td><td>%s</td></tr>
                <tr><td class="label">Manufacturer / Model</td><td>%s %s</td></tr>
                <tr><td class="label">Sanitization Standard</td><td>%s</td></tr>
                <tr><td class="label">Overwrite Passes Completed</td><td>%s</td></tr>
                <tr><td class="label">Job Start</td><td>%s</td></tr>
                <tr><td class="label">Job End</td><td>%s</td></tr>
                <tr><td class="label">Pre-Wipe Content Hash (SHA-256)</td><td class="hash">%s</td></tr>
                <tr><td class="label">Ledger Anchor Hash (SHA-256)</td><td class="hash">%s</td></tr>
                <tr><td class="label">Verified By</td><td>%s</td></tr>
                <tr><td class="label">Issue Date</td><td>%s</td></tr>
              </table>
              <p class="footer">This certificate attests that the above storage media / logical target was sanitized
              in accordance with the stated standard and independently verified. The ledger anchor hash chains this
              record to the prior entry in the tamper-evident audit log, so any retroactive alteration of this or
              any earlier record is cryptographically detectable.</p>
            </body></html>
            """.formatted(
                cert.getCertificateNumber(),
                device.getSerialNumber(),
                device.getDeviceType(),
                nullToDash(device.getManufacturer()), nullToDash(device.getModel()),
                job.getWipeStandard(),
                job.getPassesCompleted(),
                job.getStartTime(),
                job.getEndTime(),
                job.getPreWipeHash(),
                tx != null ? tx.getHashValue() : "N/A",
                verifierName,
                cert.getIssueDate()
        );
    }

    private String nullToDash(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private CertificateDTO toDto(Certificate c) {
        String verifierName = verificationLogRepository.findByWipeJob(c.getWipeJob())
                .map(v -> v.getVerifiedBy().getUsername())
                .orElse(null);
        SecureTransaction tx = secureTransactionRepository.findAll().stream()
                .filter(t -> t.getWipeJob().getId().equals(c.getWipeJob().getId()))
                .findFirst().orElse(null);

        return CertificateDTO.builder()
                .id(c.getId())
                .certificateNumber(c.getCertificateNumber())
                .wipeJobId(c.getWipeJob().getId())
                .deviceSerialNumber(c.getWipeJob().getDevice().getSerialNumber())
                .wipeStandard(c.getWipeJob().getWipeStandard().name())
                .verifierUsername(verifierName)
                .hashValue(tx != null ? tx.getHashValue() : null)
                .issueDate(c.getIssueDate())
                .build();
    }
}
