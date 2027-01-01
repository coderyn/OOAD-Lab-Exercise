package com.ooadlabexercise.control;

import java.util.ArrayList;
import java.util.List;

import com.ooadlabexercise.data.DataStore;
import com.ooadlabexercise.entity.AcademicSupervisor;
import com.ooadlabexercise.entity.CompanySupervisor;
import com.ooadlabexercise.entity.Person;
import com.ooadlabexercise.entity.Placement;
import com.ooadlabexercise.entity.WeeklyReport;

public class AcademicSupervisorController {

    private final SessionController sessionController;
    private final PlacementController placementController;
    private final DataStore dataStore;

    // Constructor
    public AcademicSupervisorController(
            SessionController sessionController,
            PlacementController placementController) {

        if (sessionController == null || placementController == null) {
            throw new IllegalArgumentException(
                "Controllers cannot be null."
            );
        }

        this.sessionController = sessionController;
        this.placementController = placementController;
        this.dataStore = DataStore.getInstance();
    }

    // Get the currently logged-in Academic Supervisor
    public AcademicSupervisor getCurrentAcademicSupervisor() {

        return requireCurrentAcademicSupervisor(null);
    }

    // Check the current Academic Supervisor account
    private AcademicSupervisor requireCurrentAcademicSupervisor(
            String requestedId) {

        String currentId = sessionController.getCurrentUserId();

        if (currentId == null || currentId.trim().isEmpty()) {
            throw new SecurityException(
                "No user is currently logged in."
            );
        }

        if (requestedId != null && !requestedId.equals(currentId)) {
            throw new SecurityException(
                "You cannot access another supervisor's account."
            );
        }

        Person currentUser = dataStore.findUserById(currentId);

        if (!(currentUser instanceof AcademicSupervisor)) {
            throw new SecurityException(
                "Only Academic Supervisors can access this function."
            );
        }

        return (AcademicSupervisor) currentUser;
    }

    // Get placements assigned to the current Academic Supervisor
    public List<Placement> getAssignedPlacements() {

        AcademicSupervisor supervisor =
                requireCurrentAcademicSupervisor(null);

        List<Placement> assignedPlacements =
                placementController.getPlacementsForAcademicSupervisor(
                    supervisor.getUserId()
                );

        List<Placement> approvedPlacements = new ArrayList<>();

        for (Placement placement : assignedPlacements) {

            if (isApproved(placement)) {
                approvedPlacements.add(placement);
            }
        }

        return approvedPlacements;
    }

    // Find and validate an assigned placement
    private Placement getApprovedPlacement(String placementId) {

        if (placementId == null || placementId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Placement ID is required."
            );
        }

        AcademicSupervisor supervisor =
                requireCurrentAcademicSupervisor(null);

        for (Placement placement : getAssignedPlacements()) {

            if (placement.getPlacementId().equals(placementId)) {

                if (!supervisor.getUserId().equals(
                        placement.getAcademicSupervisor().getUserId())) {
                    throw new SecurityException(
                        "This placement is not assigned to you."
                    );
                }

                return placement;
            }
        }

        throw new IllegalArgumentException(
            "Approved placement not found or not assigned to you."
        );
    }

    // Get weekly reports for an assigned placement
    public List<WeeklyReport> getWeeklyReports(String placementId) {

        Placement placement = getApprovedPlacement(placementId);

        return new ArrayList<>(placement.getWeeklyReports());
    }

    // Review a weekly report
    public void reviewWeeklyReport(
            String placementId,
            String reportId,
            String status,
            String feedback) {

        Placement placement = getApprovedPlacement(placementId);

        if (reportId == null || reportId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Report ID is required."
            );
        }

        for (WeeklyReport report : placement.getWeeklyReports()) {

            if (report.getReportId().equals(reportId)) {

                // Only the newest report of a week may be reviewed
                for (WeeklyReport other : placement.getWeeklyReports()) {
                    if (reportId.equals(other.getRevisionOfReportId())) {
                        throw new IllegalStateException(
                            "This report was replaced by a revision. Review the newer one.");
                    }
                }

                report.updateReview(status, feedback);
                return;
            }
        }

        throw new IllegalArgumentException(
            "Weekly report not found."
        );
    }

    // Get available Company Supervisor accounts
    public List<CompanySupervisor> getCompanySupervisors() {

        requireCurrentAcademicSupervisor(null);

        return new ArrayList<>(
            dataStore.getCompanySupervisors()
        );
    }

    /** Returns only Company Supervisors belonging to the selected placement's company. */
    public List<CompanySupervisor> getCompanySupervisorsForPlacement(String placementId) {
        Placement placement = getApprovedPlacement(placementId);
        if (placement.getApplication() == null
                || placement.getApplication().getOpportunity() == null
                || placement.getApplication().getOpportunity().getCompany() == null) {
            return new ArrayList<>();
        }

        String companyId = placement.getApplication().getOpportunity().getCompany().getCompanyId();
        List<CompanySupervisor> matching = new ArrayList<>();
        for (CompanySupervisor candidate : dataStore.getCompanySupervisors()) {
            if (candidate.getCompany() != null
                    && companyId.equals(candidate.getCompany().getCompanyId())) {
                matching.add(candidate);
            }
        }
        return matching;
    }

    // Record the Company Supervisor for a placement
    public void recordCompanySupervisor(
            String placementId,
            String companySupervisorId,
            String reportedName) {

        // Do not swap supervisors after an evaluation exists
        if (getApprovedPlacement(placementId).hasFinalEvaluation()) {
            throw new IllegalStateException(
                "The final evaluation is submitted, so the Company Supervisor cannot be changed.");
        }

        if (companySupervisorId == null
                || companySupervisorId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Please select a Company Supervisor."
            );
        }

        if (reportedName == null || reportedName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Reported Company Supervisor name is required."
            );
        }

        placementController.recordCompanySupervisor(
            placementId,
            companySupervisorId,
            reportedName.trim()
        );
    }

    // Check placement approval status
    private boolean isApproved(Placement placement) {

        return placement != null
                && "Approved".equalsIgnoreCase(placement.getStatus());
    }
}
