package com.ooadlabexercise.entity;

import java.time.LocalDate;

public class Application {
    private final String applicationId;
    private final Student student;
    private final Opportunity opportunity;
    private String status;
    private final LocalDate appliedDate;

    public Application(String applicationId, Student student, Opportunity opportunity,
                       String status, LocalDate appliedDate) {
        if (applicationId == null || applicationId.trim().isEmpty()) throw new IllegalArgumentException("Application ID is required.");
        if (student == null || opportunity == null) throw new IllegalArgumentException("Student and opportunity are required.");
        this.applicationId = applicationId.trim();
        this.student = student;
        this.opportunity = opportunity;
        this.status = status == null ? "Pending" : status;
        this.appliedDate = appliedDate == null ? LocalDate.now() : appliedDate;
    }

    public Application(String applicationId, Student student, Opportunity opportunity, LocalDate appliedDate) {
        this(applicationId, student, opportunity, "Pending", appliedDate);
    }

    public String getApplicationId() { return applicationId; }
    public Student getStudent() { return student; }
    public Opportunity getOpportunity() { return opportunity; }
    public String getStatus() { return status; }
    public LocalDate getAppliedDate() { return appliedDate; }
    public boolean isPending() { return "Pending".equalsIgnoreCase(status); }

    public void approve() { requirePending(); status = "Approved"; }
    public void reject() { requirePending(); status = "Rejected"; }
    public void cancel() { if (isPending()) status = "Cancelled"; }

    private void requirePending() {
        if (!isPending()) throw new IllegalStateException("Only a Pending application can be changed.");
    }

    @Override public String toString() { return applicationId + " - " + status; }
}
