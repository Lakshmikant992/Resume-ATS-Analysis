package com.ats.repository;

import com.ats.entity.AtsReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface AtsReportRepository extends JpaRepository<AtsReport, Long> {

    List<AtsReport> findByResumeId(Long resumeId);

    Optional<AtsReport> findByResumeIdAndJobDescriptionId(Long resumeId, Long jobDescriptionId);
}
