package com.ats.repository;

import com.ats.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByResumeId(Long resumeId);

    @Query("SELECT DISTINCT s.skillName FROM Skill s WHERE s.resume.id = :resumeId")
    List<String> findSkillNamesByResumeId(Long resumeId);
}
