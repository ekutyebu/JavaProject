package com.iuc.manager.model;

import java.time.LocalDateTime;

public class Submission {
    private int submissionId;
    private int assignmentId;
    private int studentId;
    private String studentName;
    private String submissionText;
    private LocalDateTime submissionDate;

    public Submission(int submissionId, int assignmentId, int studentId, String studentName, String submissionText,
            LocalDateTime submissionDate) {
        this.submissionId = submissionId;
        this.assignmentId = assignmentId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.submissionText = submissionText;
        this.submissionDate = submissionDate;
    }

    public int getSubmissionId() {
        return submissionId;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getSubmissionText() {
        return submissionText;
    }

    public LocalDateTime getSubmissionDate() {
        return submissionDate;
    }
}
