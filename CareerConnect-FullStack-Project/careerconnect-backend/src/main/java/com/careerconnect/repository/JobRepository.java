package com.careerconnect.repository;

import com.careerconnect.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // Search jobs by title (case-insensitive)
    List<Job> findByTitleContainingIgnoreCase(String keyword);

    // Filter jobs by location
    List<Job> findByLocationIgnoreCase(String location);
}