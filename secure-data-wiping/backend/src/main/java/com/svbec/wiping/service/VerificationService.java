package com.svbec.wiping.service;

import com.svbec.wiping.dto.VerificationRequest;
import com.svbec.wiping.dto.WipeJobDTO;

import java.util.List;

public interface VerificationService {
    List<WipeJobDTO> getPendingQueue();
    WipeJobDTO verify(Long jobId, VerificationRequest request, String verifierUsername);
}
