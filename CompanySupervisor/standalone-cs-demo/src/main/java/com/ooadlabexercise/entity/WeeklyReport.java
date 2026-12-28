package com.ooadlabexercise.entity;

import java.time.LocalDate;

public class WeeklyReport {
    private final String reportId;
    private final int week;
    private String activitySummary;
    private String status;
    private String feedbackNote;
    private final LocalDate submittedDate;
    private final String revisionOfReportId;

    public WeeklyReport(String reportId, int week, String activitySummary, String status,
                        String feedbackNote, LocalDate submittedDate, String revisionOfReportId) {
        this.reportId = reportId;
        this.week = week;
        this.activitySummary = activitySummary;
        this.status = status == null ? "Pending" : status;
        this.feedbackNote = feedbackNote;
        this.submittedDate = submittedDate == null ? LocalDate.now() : submittedDate;
        this.revisionOfReportId = revisionOfReportId;
    }

    public String getReportId() { return reportId; }
    public int getWeek() { return week; }
    public int getWeekNumber() { return week; }
    public String getActivitySummary() { return activitySummary; }
    public String getStatus() { return status; }
    public String getReviewStatus() { return status; }
    public String getFeedbackNote() { return feedbackNote; }
    public LocalDate getSubmittedDate() { return submittedDate; }
    public String getRevisionOfReportId() { return revisionOfReportId; }

    public void updateReview(String status, String feedbackNote) {
        if (status == null || status.trim().isEmpty()) throw new IllegalArgumentException("Review status is required.");
        this.status = status.trim();
        this.feedbackNote = feedbackNote == null ? "" : feedbackNote.trim();
    }
}
