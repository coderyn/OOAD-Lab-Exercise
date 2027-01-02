package com.ooadlabexercise.control;

import com.ooadlabexercise.data.DataStore;
import com.ooadlabexercise.entity.AcademicSupervisor;
import com.ooadlabexercise.entity.Application;
import com.ooadlabexercise.entity.Company;
import com.ooadlabexercise.entity.Opportunity;
import com.ooadlabexercise.entity.Placement;
import com.ooadlabexercise.entity.WeeklyReport;

import java.util.List;

public class CoordinatorController {
    private SessionController sessionController;
    private PlacementController placementController;

    public CoordinatorController(SessionController sessionController, PlacementController placementController) {
        this.sessionController = sessionController;
        this.placementController = placementController;
    }

    // 1. create a new company or update it if companyId already exists
    public Company createOrEditCompany(String companyId, String name, String industry, String address) {
        if (companyId == null || companyId.trim().isEmpty()) {
            throw new IllegalArgumentException("Company ID cannot be null or empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Company name cannot be null or empty.");
        }

        String id = companyId.trim();
        String cleanName = name.trim();
        String cleanIndustry = (industry != null) ? industry.trim() : "";
        String cleanAddress = (address != null) ? address.trim() : "";

        DataStore store = DataStore.getInstance();
        Company existingCompany = store.findCompanyById(id);

        if (existingCompany != null) {
            // Update existing company
            existingCompany.setName(cleanName);
            existingCompany.setIndustry(cleanIndustry);
            existingCompany.setAddress(cleanAddress);
            return existingCompany;
        } else {
            // Create new company
            Company newCompany = new Company(id, cleanName, cleanIndustry, cleanAddress);
            store.addCompany(newCompany);
            return newCompany;
        }
    }


    // 2. create a new opportunity or update it if opportunityId already exists
    public Opportunity createOrEditOpportunity(String opportunityId, String positionTitle, int capacity,
                                            String description, String companyId) {

        if (opportunityId == null || opportunityId.trim().isEmpty()) {
            throw new IllegalArgumentException("Opportunity ID cannot be null or empty.");
        }

        if (positionTitle == null || positionTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Position title cannot be null or empty.");
        }

        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be a positive integer.");
        }

        DataStore store = DataStore.getInstance();
        Company company = store.findCompanyById(companyId);

        if (company == null) {
            throw new IllegalArgumentException("Company not found: " + companyId);
        }

        String id = opportunityId.trim();
        String cleanTitle = positionTitle.trim();
        String cleanDescription = (description != null) ? description.trim() : "";

        Opportunity existingOpportunity = store.findOpportunityById(id);
        boolean isNew = (existingOpportunity == null);

        if (existingOpportunity != null) {

            if (capacity < existingOpportunity.getApprovedCount()) {
                throw new IllegalStateException(
                    "Capacity cannot be less than the number of approved applications ("
                    + existingOpportunity.getApprovedCount() + ")."
                );
            }

            existingOpportunity.setPositionTitle(cleanTitle);
            existingOpportunity.setCapacity(capacity);
            existingOpportunity.setDescription(cleanDescription);
            existingOpportunity.setCompany(company);

            rejectRemainingApplications(id); // Reject remaining pending applications if capacity is reached
            return existingOpportunity;

        } else {

            Opportunity newOpportunity = new Opportunity(
                id, cleanTitle, capacity, cleanDescription, company
            );

            store.addOpportunity(newOpportunity);
            company.addOpportunity(newOpportunity);

            return newOpportunity;
        }
    }
    
    // 3. Approve a Pending application, create a Placement, cancel other applications and reject remaining applications if full
    public Placement approveApplication(String applicationId) {
        DataStore store = DataStore.getInstance();
        Application application = store.findApplicationById(applicationId);

        if (application == null) {
            throw new IllegalArgumentException(
                "Application not found: " + applicationId
            );
        }

        if (!application.isPending()) {
            throw new IllegalStateException(
                "Only a Pending application can be approved."
            );
        }

        Opportunity opportunity = application.getOpportunity();

        if (!validateCapacity(opportunity.getOpportunityId())) {
            throw new IllegalStateException(
                "Cannot approve: opportunity has reached full capacity."
            );
        }

        String studentId = application.getStudent().getUserId();

        if (application.getStudent().hasApprovedPlacement() ||
            placementController.getPlacementForStudent(studentId) != null) {

            throw new IllegalStateException(
                "Student already has an approved placement."
            );
        }

        application.approve();
        Placement placement = placementController.createPlacementFromApplication(application);

        cancelOtherApplications(studentId, application.getApplicationId());

        // Automatically reject pending applications if capacity is reached
        rejectRemainingApplications(opportunity.getOpportunityId());

        return placement;
    }

    // 4. reject a Pending application
    public void rejectApplication(String applicationId) {
        Application application = DataStore.getInstance().findApplicationById(applicationId);

        if (application == null) {
            throw new IllegalArgumentException("Application not found: " + applicationId);
        }
        if (!application.isPending()) {
            throw new IllegalStateException("Only a Pending application can be rejected.");
        }

        application.reject();
    }

    //5. Delegate supervisor assignment to PlacementController
    public void assignAcademicSupervisor(String placementId, String academicSupervisorId) {
        placementController.assignAcademicSupervisor(placementId, academicSupervisorId);
    }

    //6. Build summary counts 
    public String getSummaryCounts() {
        DataStore store = DataStore.getInstance();

        int totalApplications = store.getApplications().size();
        int approvedPlacements = 0;
        int reviewedReports = 0;
        int finalEvaluations = 0;

        for (Placement placement : store.getPlacements()) {
            if ("Approved".equalsIgnoreCase(placement.getStatus())) {
                approvedPlacements++;
            }
            for (WeeklyReport report : placement.getWeeklyReports()) {
                if ("Reviewed".equalsIgnoreCase(report.getReviewStatus())) {
                    reviewedReports++;
                }
            }
            if (placement.hasFinalEvaluation()) {
                finalEvaluations++;
            }
        }

        return "Total Applications: " + totalApplications + "\n"
                + "Approved Placements: " + approvedPlacements + "\n"
                + "Reviewed Weekly Reports: " + reviewedReports + "\n"
                + "Submitted Final Evaluations: " + finalEvaluations;
    }

    //7. cancel a student's other pending applications after one is approved
    public void cancelOtherApplications(String studentId, String approvedApplicationId) {
        for (Application otherApplication : DataStore.getInstance().getApplications()) {
            if (otherApplication.getStudent() != null &&
                otherApplication.getStudent().getUserId().equals(studentId) &&
                !otherApplication.getApplicationId().equals(approvedApplicationId) &&
                otherApplication.isPending()) {
                otherApplication.cancel();
            }
        }
    }

    // 8. Read lists for the Swing UI tables and dropdowns
    public List<Company> getCompanies() {
        return DataStore.getInstance().getCompanies();
    }

    public List<Opportunity> getOpportunities() {
        return DataStore.getInstance().getOpportunities();
    }

    public List<Application> getApplications() {
        return DataStore.getInstance().getApplications();
    }

    public List<AcademicSupervisor> getAcademicSupervisors() {
        return DataStore.getInstance().getAcademicSupervisors();
    }

    public List<Placement> getPlacements() {
        return DataStore.getInstance().getPlacements();
    }

    // 9. returns true if the opportunity has not reached its capacity of approved applications
    public boolean validateCapacity (String opportunityId) {
        Opportunity opportunity = DataStore.getInstance().findOpportunityById(opportunityId);
        return opportunity != null && opportunity.hasAvailableSlot();
    }

    //10. reject remaining pending applications when an opportunity is full
    private void rejectRemainingApplications(String opportunityId) {
        Opportunity opportunity = DataStore.getInstance()
                .findOpportunityById(opportunityId);

        if (opportunity == null || opportunity.hasAvailableSlot()) {
            return;
        }

        for (Application application : opportunity.getApplications()) {
            if (application.isPending()) {
                application.reject();
            }
        }
    }
}
