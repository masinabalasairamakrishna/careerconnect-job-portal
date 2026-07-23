package com.careerconnect.repository;

import com.careerconnect.model.Applicant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicantRepository extends JpaRepository<Applicant, Long> {
    List<Applicant> findByJobId(Long jobId);
    List<Applicant> findByEmail(String email);
}