package com.ats.repository;

import com.ats.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    Optional<Resume> findByEmail(String email);

    @Query("SELECT r FROM Resume r WHERE r.atsScore >= :minScore ORDER BY r.atsScore DESC")
    List<Resume> findByAtsScoreGreaterThanEqual(Double minScore);

    @Query("SELECT r FROM Resume r ORDER BY r.uploadedAt DESC")
    List<Resume> findAllOrderByUploadedAtDesc();
}
