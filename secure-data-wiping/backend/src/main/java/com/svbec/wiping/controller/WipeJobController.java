package com.svbec.wiping.controller;

import com.svbec.wiping.dto.WipeJobDTO;
import com.svbec.wiping.service.WipeJobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wipe-jobs")
@RequiredArgsConstructor
public class WipeJobController {

    private final WipeJobService wipeJobService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TECHNICIAN')")
    public ResponseEntity<WipeJobDTO> submit(@Valid @RequestBody WipeJobDTO dto, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wipeJobService.submitJob(dto, auth.getName()));
    }

    @PostMapping("/{id}/execute")
    @PreAuthorize("hasAnyRole('ADMIN','TECHNICIAN')")
    public ResponseEntity<WipeJobDTO> execute(@PathVariable Long id) {
        return ResponseEntity.ok(wipeJobService.executeJob(id));
    }

    @GetMapping
    public ResponseEntity<List<WipeJobDTO>> getAll(@RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return ResponseEntity.ok(wipeJobService.getByStatus(status));
        }
        return ResponseEntity.ok(wipeJobService.getAll());
    }

    @GetMapping("/mine")
    public ResponseEntity<List<WipeJobDTO>> getMine(Authentication auth) {
        return ResponseEntity.ok(wipeJobService.getMyJobs(auth.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WipeJobDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(wipeJobService.getById(id));
    }
}
