package com.koi.chatbot.service;

import com.koi.chatbot.model.MoodleAssessment;
import com.koi.chatbot.repository.MoodleAssessmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MoodleService {

    private final MoodleAssessmentRepository repository;

    public MoodleService(MoodleAssessmentRepository repository) {
        this.repository = repository;
    }

    public List<MoodleAssessment> getAssessmentsForStudent(String userId) {
        return repository.findByUserId(userId);
    }
}
