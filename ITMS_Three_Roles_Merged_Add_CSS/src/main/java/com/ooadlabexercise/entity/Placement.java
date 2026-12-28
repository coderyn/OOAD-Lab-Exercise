package com.ooadlabexercise.entity;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Placement {
    private String placementId;
    private LocalDate startDate;
    private String status;
    private String reportedCompanySupervisorName;

    private Application application;
    private AcademicSupervisor academicSupervisor;
    private CompanySupervisor companySupervisor;
    private List<WeeklyReport> weeklyReports;
    private FinalEvaluation finalEvaluation;

    public Placement(String placementId, LocalDate startDate,
                     String status, Application application) {
        this.placementId = placementId;
        this.startDate = startDate;
        this.status = status;
        this.application = application;
        this.weeklyReports = new ArrayList<>();
    }

    public String getPlacementId() {
        return placementId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public String getStatus() {
        return status;
    }

    public String getReportedCompanySupervisorName() {
        return reportedCompanySupervisorName;
    }

    public Application getApplication() {
        return application;
    }

    public AcademicSupervisor getAcademicSupervisor() {
        return academicSupervisor;
    }

    public CompanySupervisor getCompanySupervisor() {
        return companySupervisor;
    }

    public List<WeeklyReport> getWeeklyReports() {
        return weeklyReports;
    }

    public FinalEvaluation getFinalEvaluation() {
        return finalEvaluation;
    }

    public void assignAcademicSupervisor(AcademicSupervisor AcademicSupervisor) {
        this.academicSupervisor = AcademicSupervisor;
    }

    public void recordCompanySupervisor(CompanySupervisor CompanySupervisor, String reportedName) {
        this.companySupervisor = CompanySupervisor;
        this.reportedCompanySupervisorName = reportedName;
    }

    public void addWeeklyReport(WeeklyReport report) {
        if (report != null) {
            weeklyReports.add(report);
        }
    }

    // Returns true if this week is already taken (blocks submission).
    // Returns false if no report exists yet, OR it is a valid revision
    // of a previous report marked "Revision Required".

    public boolean hasReportForWeek(int week, boolean isRevision) {
        boolean weekExists = false;
        boolean hasRevisionRequired = false;

        for (WeeklyReport report : weeklyReports) {
            if (report.getWeek() == week) {
                weekExists = true;
                if ("Revision Required".equalsIgnoreCase(report.getStatus())) {
                    hasRevisionRequired = true;
                }
            }
        }

        if (!weekExists) {
            return false; // No report exists for this week
        } else if (hasRevisionRequired && isRevision) {
            return false; // A revision is allowed
        } else {
            return true; // Week already taken
        }
    }

    public void setFinalEvaluation(FinalEvaluation finalEval) {
        if (finalEval == null) {
            throw new IllegalArgumentException("Final evaluation cannot be null.");
        }
        if (this.finalEvaluation != null) {
            throw new IllegalStateException("A final evaluation has already been submitted for this placement.");
        }
        this.finalEvaluation = finalEval;
    }

    public boolean hasFinalEvaluation() {
        return finalEvaluation != null;
    }
}
