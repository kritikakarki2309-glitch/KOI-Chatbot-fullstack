package com.koi.chatbot.config;

import com.koi.chatbot.model.MoodleAssessment;
import com.koi.chatbot.repository.MoodleAssessmentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final MoodleAssessmentRepository repo;

    public DataLoader(MoodleAssessmentRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            repo.save(new MoodleAssessment(
                    "20031099", "ICT302",
                    "Assessment 1 – Weekly Progress Reports",
                    "Weekly, Weeks 2–11 (T325)", "20%"
            ));

            repo.save(new MoodleAssessment(
                    "20031099", "ICT302",
                    "Assessment 2 – Final Report",
                    "Week 11 (T325)", "40%"
            ));

            repo.save(new MoodleAssessment(
                    "20031099", "ICT302",
                    "Assessment 2 – Group Activity Log",
                    "Week 11 (T325)", "10%"
            ));

            repo.save(new MoodleAssessment(
                    "20031099", "ICT302",
                    "Assessment 3 – Presentation",
                    "Week 12 (T325)", "20%"
            ));

            repo.save(new MoodleAssessment(
                    "20031099", "ICT302",
                    "Assessment 3 – Demonstration",
                    "Week 12 (T325)", "10%"
            ));
        }
    }
}
