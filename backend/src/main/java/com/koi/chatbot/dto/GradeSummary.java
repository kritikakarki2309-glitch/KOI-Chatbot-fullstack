package com.koi.chatbot.dto;

public class GradeSummary {

    private String courseCode;
    private String itemName;
    private Double score;
    private Double maxScore;

    public GradeSummary() {}

    public GradeSummary(String courseCode, String itemName, Double score, Double maxScore) {
        this.courseCode = courseCode;
        this.itemName = itemName;
        this.score = score;
        this.maxScore = maxScore;
    }

    public String getCourseCode() { return courseCode; }
    public String getItemName() { return itemName; }
    public Double getScore() { return score; }
    public Double getMaxScore() { return maxScore; }

    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public void setScore(Double score) { this.score = score; }
    public void setMaxScore(Double maxScore) { this.maxScore = maxScore; }
}
