package com.koi.chatbot.dto;

public class StudentCourseInfo {

    private String code;
    private String name;

    public StudentCourseInfo() {}

    public StudentCourseInfo(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }

    public void setCode(String code) { this.code = code; }
    public void setName(String name) { this.name = name; }
}
