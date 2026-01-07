package com.iuc.manager.model;

import java.time.LocalDateTime;

public class Assignment {
    private int assignmentId;
    private int courseId;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private String assignmentType;

    public Assignment(int assignmentId, int courseId, String title, String description, LocalDateTime dueDate,
            String assignmentType) {
        this.assignmentId = assignmentId;
        this.courseId = courseId;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.assignmentType = assignmentType;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public String getAssignmentType() {
        return assignmentType;
    }
}
