package com.koi.chatbot.dto;

import java.time.LocalDate;

public class UpcomingAssignment {

    private String courseCode;
    private String title;
    private LocalDate dueDate;

    public UpcomingAssignment() {}

    public UpcomingAssignment(String courseCode, String title, LocalDate dueDate) {
        this.courseCode = courseCode;
        this.title = title;
        this.dueDate = dueDate;
    }

    public String getCourseCode() { return courseCode; }
    public String getTitle() { return title; }
    public LocalDate getDueDate() { return dueDate; }

    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public void setTitle(String title) { this.title = title; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}

