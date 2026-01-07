package com.iuc.manager.model;

public class ExamResult {
    private String assignmentTitle;
    private double score;

    public ExamResult(String assignmentTitle, double score) {
        this.assignmentTitle = assignmentTitle;
        this.score = score;
    }

    public String getAssignmentTitle() { return assignmentTitle; }
    public double getScore() { return score; }
}
