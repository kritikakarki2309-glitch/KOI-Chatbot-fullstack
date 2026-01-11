package com.koi.chatbot.model;

import jakarta.persistence.*;

@Entity
public class MoodleAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String unitCode;
    private String title;
    private String dueDate;
    private String weight;
    private String userId;

    public MoodleAssessment() {}

    public MoodleAssessment(String userId, String unitCode, String title, String dueDate, String weight) {
        this.userId = userId;
        this.unitCode = unitCode;
        this.title = title;
        this.dueDate = dueDate;
        this.weight = weight;
    }

    public Long getId() {
        return id;
    }

    public String getUnitCode() {
        return unitCode;
    }

    public String getTitle() {
        return title;
    }

    public String getDueDate() {
        return dueDate;
    }

    public String getWeight() {
        return weight;
    }

    public String getUserId() {
        return userId;
    }
}
