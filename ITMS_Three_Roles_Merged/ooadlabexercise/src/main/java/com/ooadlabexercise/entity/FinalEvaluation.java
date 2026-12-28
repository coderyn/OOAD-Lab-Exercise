package com.ooadlabexercise.entity;

import java.time.LocalDate;

public class FinalEvaluation {
    private final String evaluationId;
    private final int workPerformanceScore;
    private final int professionalismScore;
    private final int communicationScore;
    private final String comment;
    private final LocalDate submittedDate;

    public FinalEvaluation(String evaluationId, int workPerformanceScore,
                           int professionalismScore, int communicationScore,
                           String comment, LocalDate submittedDate) {
        validateScore(workPerformanceScore, "Work performance");
        validateScore(professionalismScore, "Professionalism");
        validateScore(communicationScore, "Communication");
        if (comment == null || comment.trim().isEmpty()) {
            throw new IllegalArgumentException("A short evaluation comment is required.");
        }
        this.evaluationId = evaluationId;
        this.workPerformanceScore = workPerformanceScore;
        this.professionalismScore = professionalismScore;
        this.communicationScore = communicationScore;
        this.comment = comment.trim();
        this.submittedDate = submittedDate == null ? LocalDate.now() : submittedDate;
    }

    private static void validateScore(int score, String label) {
        if (score < 1 || score > 5) throw new IllegalArgumentException(label + " score must be between 1 and 5.");
    }

    public String getEvaluationId() { return evaluationId; }
    public int getWorkPerformanceScore() { return workPerformanceScore; }
    public int getProfessionalismScore() { return professionalismScore; }
    public int getCommunicationScore() { return communicationScore; }
    public String getComment() { return comment; }
    public LocalDate getSubmittedDate() { return submittedDate; }
    public double calculateAverageScore() {
        return (workPerformanceScore + professionalismScore + communicationScore) / 3.0;
    }

    @Override public String toString() {
        return evaluationId + " (average " + String.format("%.2f", calculateAverageScore()) + ")";
    }
}
