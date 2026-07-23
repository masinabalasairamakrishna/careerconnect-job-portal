package com.careerconnect.controller;

import com.careerconnect.model.Applicant;
import com.careerconnect.model.Job;
import com.careerconnect.repository.ApiResponse;
import com.careerconnect.repository.ApplicantRepository;
import com.careerconnect.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/applications")
@CrossOrigin(origins = "*")
public class ApplicantController {

    @Autowired
    private ApplicantRepository applicantRepository;

    @Autowired
    private JobRepository jobRepository;

    @GetMapping("/job/{jobId}")
    public ResponseEntity<ApiResponse<List<Applicant>>> getApplicantsByJob(@PathVariable Long jobId) {
        List<Applicant> applicants = applicantRepository.findByJobId(jobId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Fetched applicants successfully", applicants));
    }

    @GetMapping("/candidate")
    public ResponseEntity<?> getApplicationsByEmail(@RequestParam String email) {
        List<Applicant> apps = applicantRepository.findByEmail(email);
        return ResponseEntity.ok(apps);
    }

    @PatchMapping("/{applicantId}/status")
    public ResponseEntity<ApiResponse<Applicant>> updateApplicationStatus(
            @PathVariable Long applicantId,
            @RequestBody Map<String, String> payload) {

        String newStatus = payload.get("status");
        return applicantRepository.findById(applicantId).map(applicant -> {
            applicant.setStatus(newStatus);
            Applicant updated = applicantRepository.save(applicant);
            return ResponseEntity.ok(new ApiResponse<>(true, "Status updated successfully", updated));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse<Applicant>(false, "Applicant not found", null)));
    }

    @PostMapping(value = "/apply-with-file/{jobId}", consumes = {"multipart/form-data"})
    public ResponseEntity<ApiResponse<Applicant>> applyWithFile(
            @PathVariable Long jobId,
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("file") MultipartFile file) {

        return jobRepository.findById(jobId).map(job -> {
            try {
                String uploadDir = "uploads/";
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path filePath = uploadPath.resolve(filename);
                Files.copy(file.getInputStream(), filePath);

                String fileDownloadUri = "http://localhost:8081/uploads/" + filename;

                Applicant applicant = new Applicant(fullName, email, fileDownloadUri);
                applicant.setJob(job);

                Applicant savedApplicant = applicantRepository.save(applicant);
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(new ApiResponse<Applicant>(true, "Application submitted successfully", savedApplicant));

            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(new ApiResponse<Applicant>(false, "Failed to upload file: " + e.getMessage(), null));
            }
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse<Applicant>(false, "Job not found", null)));
    }
}