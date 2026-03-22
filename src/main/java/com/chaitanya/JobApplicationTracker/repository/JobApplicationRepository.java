package com.chaitanya.JobApplicationTracker.repository;

import com.chaitanya.JobApplicationTracker.models.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JobApplicationRepository extends JpaRepository<JobApplication,Long> {

    List<JobApplication> findByPersonUuid(UUID personUuid);

    List<JobApplication> findByPersonUuidAndStatus(UUID personUuid, String status);

    List<JobApplication> findByPersonUuidAndCompanyNameContainingIgnoreCase(UUID personUuid, String companyName);

    List<JobApplication> findByPersonUuidAndJobRoleContainingIgnoreCase(UUID personUuid, String jobRole);
}
