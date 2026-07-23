package com.careerconnect.controller;

import com.careerconnect.model.Job;
import com.careerconnect.repository.ApiResponse;
import com.careerconnect.repository.JobRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
@CrossOrigin(origins = "*")
public class JobController {

    @Autowired
    private JobRepository jobRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Job>>> getAllJobs() {
        List<Job> jobs = jobRepository.findAll();
        ApiResponse<List<Job>> response = new ApiResponse<>(true, "Jobs retrieved successfully", jobs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Job>>> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location) {

        List<Job> results;
        if (keyword != null && !keyword.trim().isEmpty()) {
            results = jobRepository.findByTitleContainingIgnoreCase(keyword);
        } else if (location != null && !location.trim().isEmpty()) {
            results = jobRepository.findByLocationIgnoreCase(location);
        } else {
            results = jobRepository.findAll();
        }

        ApiResponse<List<Job>> response = new ApiResponse<>(true, "Search completed successfully", results);
        return ResponseEntity.ok(response);
    }


    @PostMapping
    public ResponseEntity<ApiResponse<Job>> createJob(@Valid @RequestBody Job job) {
        Job savedJob = jobRepository.save(job);
        ApiResponse<Job> response = new ApiResponse<>(true, "Job post created successfully", savedJob);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}