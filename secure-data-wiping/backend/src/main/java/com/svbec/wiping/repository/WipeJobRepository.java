package com.svbec.wiping.repository;

import com.svbec.wiping.entity.JobStatus;
import com.svbec.wiping.entity.User;
import com.svbec.wiping.entity.WipeJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WipeJobRepository extends JpaRepository<WipeJob, Long> {
    List<WipeJob> findByStatus(JobStatus status);
    List<WipeJob> findByRequestedBy(User user);
    List<WipeJob> findTop10ByOrderByCreatedDateDesc();
    long countByStatus(JobStatus status);
}
