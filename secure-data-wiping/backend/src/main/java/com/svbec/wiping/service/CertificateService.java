package com.svbec.wiping.service;

import com.svbec.wiping.dto.CertificateDTO;

import java.util.List;

public interface CertificateService {
    List<CertificateDTO> getAll();
    CertificateDTO getByJobId(Long jobId);
    byte[] generatePdf(Long certificateId);
}
