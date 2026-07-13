package com.svbec.wiping.controller;

import com.svbec.wiping.dto.VerificationRequest;
import com.svbec.wiping.dto.WipeJobDTO;
import com.svbec.wiping.service.VerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/verification")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AUDITOR')")
public class VerificationController {

    private final VerificationService verificationService;

    @GetMapping("/queue")
    public ResponseEntity<List<WipeJobDTO>> queue() {
        return ResponseEntity.ok(verificationService.getPendingQueue());
    }

    @PutMapping("/{jobId}")
    public ResponseEntity<WipeJobDTO> verify(@PathVariable Long jobId,
                                              @Valid @RequestBody VerificationRequest request,
                                              Authentication auth) {
        return ResponseEntity.ok(verificationService.verify(jobId, request, auth.getName()));
    }
}
