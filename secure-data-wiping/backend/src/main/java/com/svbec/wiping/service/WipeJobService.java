package com.svbec.wiping.service;

import com.svbec.wiping.dto.WipeJobDTO;

import java.util.List;

public interface WipeJobService {
    WipeJobDTO submitJob(WipeJobDTO dto, String username);
    WipeJobDTO executeJob(Long jobId);
    WipeJobDTO getById(Long id);
    List<WipeJobDTO> getAll();
    List<WipeJobDTO> getByStatus(String status);
    List<WipeJobDTO> getMyJobs(String username);
}
