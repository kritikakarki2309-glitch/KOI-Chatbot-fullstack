package com.koi.chatbot.controller;

import com.koi.chatbot.model.MoodleAssessment;
import com.koi.chatbot.service.MoodleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/moodle")
@CrossOrigin
public class MoodleController {

    private final MoodleService moodleService;

    public MoodleController(MoodleService moodleService) {
        this.moodleService = moodleService;
    }

    @GetMapping("/assessments/{userId}")
    public List<MoodleAssessment> getAssessments(@PathVariable String userId) {
        return moodleService.getAssessmentsForStudent(userId);
    }
}
