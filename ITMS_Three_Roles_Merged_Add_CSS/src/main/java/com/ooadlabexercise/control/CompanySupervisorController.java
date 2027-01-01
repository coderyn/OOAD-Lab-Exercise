package com.ooadlabexercise.control;

import com.ooadlabexercise.data.DataStore;
import com.ooadlabexercise.entity.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Business logic for the Company Supervisor module. */
public class CompanySupervisorController {
    private final SessionController sessionController;
    private final PlacementController placementController;
    private final DataStore dataStore;

    public CompanySupervisorController(SessionController sessionController,
                                       PlacementController placementController) {
        if (sessionController == null || placementController == null) {
            throw new IllegalArgumentException("SessionController and PlacementController are required.");
        }
        this.sessionController = sessionController;
        this.placementController = placementController;
        this.dataStore = DataStore.getInstance();
    }

    /** Returns approved placements recorded against the currently logged-in Company Supervisor. */
    public List<Placement> getAssignedInterns(String companySupId) {
        CompanySupervisor supervisor = requireCurrentSupervisor(companySupId);
        List<Placement> result = new ArrayList<>();
        for (Placement placement : placementController.getPlacementsForCompanySupervisor(supervisor.getUserId())) {
            if (isApproved(placement)) result.add(placement);
        }
        return result;
    }

    /** Returns one assigned approved placement; prevents access to another supervisor's placement. */
    public Placement getApprovedPlacement(String placementId) {
        CompanySupervisor supervisor = requireCurrentSupervisor(null);
        for (Placement placement : placementController.getPlacementsForCompanySupervisor(supervisor.getUserId())) {
            if (placementId != null && placementId.equals(placement.getPlacementId()) && isApproved(placement)) {
                return placement;
            }
        }
        throw new IllegalArgumentException("The selected placement is not assigned to your account or is not approved.");
    }

    /** Submits exactly one final evaluation for an assigned approved placement. */
    public FinalEvaluation submitFinalEvaluation(String placementId, int work, int professionalism,
                                                  int communication, String comment) {
        Placement placement = getApprovedPlacement(placementId);
        CompanySupervisor currentSupervisor = requireCurrentSupervisor(null);
        if (!validateEvaluationEligibility(placement, currentSupervisor.getUserId())) {
            throw new IllegalStateException("The placement is not eligible for evaluation by the current supervisor.");
        }
        if (placement.hasFinalEvaluation()) {
            throw new IllegalStateException("A final evaluation has already been submitted for this placement.");
        }
        if (!validateScores(work, professionalism, communication)) {
            throw new IllegalArgumentException("All evaluation scores must be between 1 and 5.");
        }
        if (comment == null || comment.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a short evaluation comment.");
        }
        if (comment.trim().length() > 500) {
            throw new IllegalArgumentException("The evaluation comment must be 500 characters or fewer.");
        }

        FinalEvaluation evaluation = new FinalEvaluation(
                generateEvaluationId(), work, professionalism, communication,
                comment.trim(), LocalDate.now());
        // Placement owns the one-to-zero-or-one FinalEvaluation association.
        placement.setFinalEvaluation(evaluation);
        return evaluation;
    }

    /** Returns the submitted evaluation only when the current supervisor owns the placement. */
    public FinalEvaluation getSubmittedEvaluation(String placementId) {
        Placement placement = getApprovedPlacement(placementId);
        FinalEvaluation evaluation = placement.getFinalEvaluation();
        if (evaluation == null) {
            throw new IllegalStateException("No final evaluation has been submitted for this placement yet.");
        }
        return evaluation;
    }

    /** Alias matching the UML operation name. */
    public FinalEvaluation getFinalEvaluation(String placementId) {
        return getSubmittedEvaluation(placementId);
    }

    /** UML helper operation: eligibility check for a particular placement and supervisor. */
    public boolean validateEvaluationEligibility(Placement placement, String supervisorId) {
        if (placement == null || supervisorId == null) return false;
        if (!supervisorId.equals(sessionController.getCurrentUserId())) return false;
        CompanySupervisor current = dataStore.findCompanySupervisorById(supervisorId);
        return current != null
                && isApproved(placement)
                && placement.getCompanySupervisor() != null
                && supervisorId.equals(placement.getCompanySupervisor().getUserId());
    }

    /** UML helper operation: all three rubric scores must be in the inclusive range 1–5. */
    public boolean validateScores(int work, int professionalism, int communication) {
        return inRange(work) && inRange(professionalism) && inRange(communication);
    }

    // The following read-only methods support the four information views shown in the group's CS boundary draft.
    // They derive the supervisor's company scope from placements assigned to the current supervisor.
    public List<Company> getCompaniesForCurrentSupervisor() {
        Map<String, Company> unique = new LinkedHashMap<>();

        // Show the company linked to this sample account even before a placement
        // has been recorded against the supervisor. Placement visibility remains
        // controlled separately by getAssignedInterns().
        CompanySupervisor supervisor = requireCurrentSupervisor(null);
        Company ownCompany = supervisor.getCompany();
        if (ownCompany != null) {
            unique.put(ownCompany.getCompanyId(), ownCompany);
        }

        // Also retain any company represented by an assigned placement, so older
        // records remain visible even if the account's company link is missing.
        for (Placement p : getAllAssignedPlacements()) {
            Company c = companyOf(p);
            if (c != null) unique.put(c.getCompanyId(), c);
        }
        return new ArrayList<>(unique.values());
    }

    public List<Opportunity> getOpportunitiesForCurrentSupervisor() {
        List<Opportunity> result = new ArrayList<>();
        for (Company company : getCompaniesForCurrentSupervisor()) {
            for (Opportunity opportunity : company.getOpportunities()) {
                if (!result.contains(opportunity)) result.add(opportunity);
            }
        }
        // Also inspect the shared store in case an opportunity was registered there but not added to Company.opportunities.
        for (Opportunity opportunity : dataStore.getOpportunities()) {
            Company c = opportunity.getCompany();
            if (c != null && containsCompany(getCompaniesForCurrentSupervisor(), c.getCompanyId())
                    && !result.contains(opportunity)) result.add(opportunity);
        }
        return result;
    }

    public List<Application> getApplicationsForCurrentSupervisor() {
        List<Application> result = new ArrayList<>();
        List<String> companyIds = new ArrayList<>();
        for (Company c : getCompaniesForCurrentSupervisor()) companyIds.add(c.getCompanyId());
        for (Application application : dataStore.getApplications()) {
            Opportunity opportunity = application.getOpportunity();
            Company company = opportunity == null ? null : opportunity.getCompany();
            if (company != null && companyIds.contains(company.getCompanyId())) result.add(application);
        }
        return result;
    }

    public List<AcademicSupervisor> getAcademicSupervisorsForCurrentSupervisor() {
        Map<String, AcademicSupervisor> unique = new LinkedHashMap<>();
        for (Placement placement : getAllAssignedPlacements()) {
            AcademicSupervisor academic = placement.getAcademicSupervisor();
            if (academic != null) unique.put(academic.getUserId(), academic);
        }
        return new ArrayList<>(unique.values());
    }

    public CompanySupervisor getCurrentCompanySupervisor() {
        return requireCurrentSupervisor(null);
    }

    private List<Placement> getAllAssignedPlacements() {
        CompanySupervisor supervisor = requireCurrentSupervisor(null);
        return placementController.getPlacementsForCompanySupervisor(supervisor.getUserId());
    }

    private CompanySupervisor requireCurrentSupervisor(String requestedId) {
        String currentId = sessionController.getCurrentUserId();
        if (currentId == null || currentId.trim().isEmpty()) {
            throw new IllegalStateException("Please select a Company Supervisor sample account first.");
        }
        if (requestedId != null && !requestedId.equals(currentId)) {
            throw new SecurityException("The requested supervisor does not match the current session.");
        }
        Person current = dataStore.findUserById(currentId);
        if (!(current instanceof CompanySupervisor)) {
            throw new SecurityException("The current account is not a Company Supervisor account.");
        }
        return (CompanySupervisor) current;
    }

    private boolean isApproved(Placement placement) {
        return placement != null && "Approved".equalsIgnoreCase(placement.getStatus());
    }

    private boolean inRange(int score) { return score >= 1 && score <= 5; }

    private Company companyOf(Placement placement) {
        if (placement == null || placement.getApplication() == null
                || placement.getApplication().getOpportunity() == null) return null;
        return placement.getApplication().getOpportunity().getCompany();
    }

    private boolean containsCompany(List<Company> companies, String companyId) {
        for (Company company : companies) if (company.getCompanyId().equals(companyId)) return true;
        return false;
    }

    private String generateEvaluationId() {
        int next = 1;
        for (Placement placement : dataStore.getPlacements()) {
            if (placement.hasFinalEvaluation()) next++;
        }
        return String.format("FE-%03d", next);
    }
}
