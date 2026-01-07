package com.iuc.manager.model;

public class Course {
    private int id;
    private String courseCode;
    private String courseName;
    private String description;

    public Course(int id, String courseCode, String courseName, String description) {
        this.id = id;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.description = description;
    }

    public int getId() { return id; }
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public String getDescription() { return description; }
}
