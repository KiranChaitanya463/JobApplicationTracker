package com.chaitanya.JobApplicationTracker.service;

import com.chaitanya.JobApplicationTracker.dto.JobApplicationRequest;
import com.chaitanya.JobApplicationTracker.dto.JobApplicationResponse;
import com.chaitanya.JobApplicationTracker.models.JobApplication;
import com.chaitanya.JobApplicationTracker.models.Person;
import com.chaitanya.JobApplicationTracker.repository.JobApplicationRepository;
import com.chaitanya.JobApplicationTracker.repository.PersonRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final PersonRepository personRepository;

    public JobApplicationService(JobApplicationRepository jobApplicationRepository, PersonRepository personRepository) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.personRepository = personRepository;
    }

    public JobApplicationResponse createJobApplication(UUID personUuid, JobApplicationRequest request) {
        Person person = personRepository.findByUuid(personUuid)
                .orElseThrow(() -> new RuntimeException("Person not found"));

        JobApplication job = new JobApplication();
        job.setUuid(UUID.randomUUID());
        job.setCreatedAt(LocalDateTime.now());
        job.setUpdatedAt(LocalDateTime.now());
        job.setCompanyName(request.getCompanyName());
        job.setJobRole(request.getJobRole());
        job.setPlatform(request.getPlatform());
        job.setStatus(request.getStatus());
        job.setJobLink(request.getJobLink());
        job.setNotes(request.getNotes());
        job.setApplicationDate(request.getApplicationDate());
        job.setFollowUpDate(request.getFollowUpDate());
        job.setPerson(person);

        JobApplication saved = jobApplicationRepository.save(job);

        return mapToResponse(saved);
    }

    public List<JobApplicationResponse> getAllApplications(UUID personUuid) {
        return jobApplicationRepository.findByPersonUuid(personUuid)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private JobApplicationResponse mapToResponse(JobApplication job) {
        JobApplicationResponse resp = new JobApplicationResponse();
        resp.setUuid(job.getUuid());
        resp.setCompanyName(job.getCompanyName());
        resp.setJobRole(job.getJobRole());
        resp.setPlatform(job.getPlatform());
        resp.setStatus(job.getStatus());
        resp.setJobLink(job.getJobLink());
        resp.setNotes(job.getNotes());
        resp.setApplicationDate(job.getApplicationDate());
        resp.setFollowUpDate(job.getFollowUpDate());
        return resp;
    }

    public JobApplicationResponse updateJobApplication(UUID personUuid, UUID jobUuid, JobApplicationRequest request) {
        JobApplication job = jobApplicationRepository.findByPersonUuid(personUuid).stream()
                .filter(j -> j.getUuid().equals(jobUuid))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Job application not found"));

        job.setCompanyName(request.getCompanyName());
        job.setJobRole(request.getJobRole());
        job.setPlatform(request.getPlatform());
        job.setStatus(request.getStatus());
        job.setJobLink(request.getJobLink());
        job.setNotes(request.getNotes());
        job.setApplicationDate(request.getApplicationDate());
        job.setFollowUpDate(request.getFollowUpDate());
        job.setUpdatedAt(LocalDateTime.now());

        JobApplication updated = jobApplicationRepository.save(job);
        return mapToResponse(updated);
    }

    public void deleteJobApplication(UUID personUuid, UUID jobUuid) {
        JobApplication job = jobApplicationRepository.findByPersonUuid(personUuid).stream()
                .filter(j -> j.getUuid().equals(jobUuid))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Job application not found"));

        jobApplicationRepository.delete(job);
    }

    public List<JobApplicationResponse> searchApplications(UUID personUuid, String status, String companyName, String jobRole) {
        List<JobApplication> jobs = jobApplicationRepository.findByPersonUuid(personUuid);

        if (status != null && !status.isEmpty()) {
            jobs = jobs.stream()
                    .filter(j -> j.getStatus().equalsIgnoreCase(status))
                    .toList();
        }
        if (companyName != null && !companyName.isEmpty()) {
            jobs = jobs.stream()
                    .filter(j -> j.getCompanyName().toLowerCase().contains(companyName.toLowerCase()))
                    .toList();
        }
        if (jobRole != null && !jobRole.isEmpty()) {
            jobs = jobs.stream()
                    .filter(j -> j.getJobRole().toLowerCase().contains(jobRole.toLowerCase()))
                    .toList();
        }

        return jobs.stream().map(this::mapToResponse).toList();
    }
}