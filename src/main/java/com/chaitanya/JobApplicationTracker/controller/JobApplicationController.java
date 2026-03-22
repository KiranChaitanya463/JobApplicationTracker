package com.chaitanya.JobApplicationTracker.controller;

import com.chaitanya.JobApplicationTracker.dto.JobApplicationRequest;
import com.chaitanya.JobApplicationTracker.dto.JobApplicationResponse;
import com.chaitanya.JobApplicationTracker.service.JobApplicationService;
import com.chaitanya.JobApplicationTracker.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("jat/jobs")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;
    private final JwtService jwtService;

    public JobApplicationController(JobApplicationService jobApplicationService, JwtService jwtService) {
        this.jobApplicationService = jobApplicationService;
        this.jwtService = jwtService;
    }

    @PostMapping
    public ResponseEntity<JobApplicationResponse> createJob(
            @RequestBody JobApplicationRequest request,
            HttpServletRequest httpRequest
    ) {
        String authHeader = httpRequest.getHeader("Authorization");
        String token = authHeader.substring(7);
        UUID personUuid = jwtService.extractPersonUuid(token);
        JobApplicationResponse response = jobApplicationService.createJobApplication(personUuid, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<JobApplicationResponse>> getAllJobs(HttpServletRequest httpRequest) {
        String authHeader = httpRequest.getHeader("Authorization");
        String token = authHeader.substring(7);
        UUID personUuid = jwtService.extractPersonUuid(token);
        List<JobApplicationResponse> jobs = jobApplicationService.getAllApplications(personUuid);
        return ResponseEntity.ok(jobs);
    }

    @PutMapping("/{jobUuid}")
    public ResponseEntity<JobApplicationResponse> updateJob(
            @PathVariable UUID jobUuid,
            @RequestBody JobApplicationRequest request,
            HttpServletRequest httpRequest
    ) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        UUID personUuid = jwtService.extractPersonUuid(token);
        JobApplicationResponse response = jobApplicationService.updateJobApplication(personUuid, jobUuid, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{jobUuid}")
    public ResponseEntity<String> deleteJob(
            @PathVariable UUID jobUuid,
            HttpServletRequest httpRequest
    ) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        UUID personUuid = jwtService.extractPersonUuid(token);
        jobApplicationService.deleteJobApplication(personUuid, jobUuid);
        return ResponseEntity.ok("Job application deleted successfully");
    }

    @GetMapping("/search")
    public ResponseEntity<List<JobApplicationResponse>> searchJobs(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String jobRole,
            HttpServletRequest httpRequest
    ) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        UUID personUuid = jwtService.extractPersonUuid(token);

        List<JobApplicationResponse> results = jobApplicationService.searchApplications(personUuid, status, companyName, jobRole);
        return ResponseEntity.ok(results);
    }
}