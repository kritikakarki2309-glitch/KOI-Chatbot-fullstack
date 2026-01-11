package com.koi.chatbot.repository;

import com.koi.chatbot.model.MoodleAssessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MoodleAssessmentRepository extends JpaRepository<MoodleAssessment, Long> {
    List<MoodleAssessment> findByUserId(String userId);
}
