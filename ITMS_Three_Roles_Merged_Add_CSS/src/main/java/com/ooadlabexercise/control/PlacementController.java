package com.ooadlabexercise.control;

import com.ooadlabexercise.data.DataStore;
import com.ooadlabexercise.entity.Placement;
import com.ooadlabexercise.entity.AcademicSupervisor;
import com.ooadlabexercise.entity.CompanySupervisor;
import com.ooadlabexercise.entity.Application;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PlacementController {

    // 1. Creates a new Placement when an Application is approved
    public Placement createPlacementFromApplication(Application application) {
        if (application == null) {
            throw new IllegalArgumentException("Application cannot be null");
        }
        if (!"Approved".equalsIgnoreCase(application.getStatus())) {
            throw new IllegalStateException("Placement can only be created for an Approved application.");
        }

        DataStore store = DataStore.getInstance();

        //Prevent creating a duplicate placement for the same application
        for (Placement existing : store.getPlacements()) {
            if (existing.getApplication() != null && existing.getApplication().getApplicationId().equals(application.getApplicationId())) {
                throw new IllegalStateException("A placement already exists for this application.");
            }

        }
            
        String placementId = "PL-" + String.format("%03d", store.getPlacements().size() + 1);
        Placement placement = new Placement(placementId, LocalDate.now(), "Approved", application);
        store.addPlacement(placement);
        return placement;
    }

    //2. Coordinator assigns one academic supervisor to an approved placement
    public void assignAcademicSupervisor(String placementId, String academicSupervisorId) {
        DataStore store = DataStore.getInstance();

        Placement placement = store.getPlacementById(placementId);
        if (placement == null) {
            throw new IllegalArgumentException("Placement not found: " + placementId);
        }
        if (!"Approved".equalsIgnoreCase(placement.getStatus())) {
            throw new IllegalStateException("Academic supervisor can only be assigned to an Approved placement.");
        }

        AcademicSupervisor academicSupervisor = store.findAcademicSupervisorById(academicSupervisorId);
        if (academicSupervisor == null) {
            throw new IllegalArgumentException("Academic Supervisor not found: " + academicSupervisorId);
        }

        placement.assignAcademicSupervisor(academicSupervisor);
    }

    //3. Academic supervisor records the company supervisor reported by the student
    public void recordCompanySupervisor(String placementId, String companySupervisorId, String reportedName) {
        DataStore store = DataStore.getInstance();

        Placement placement = store.getPlacementById(placementId);
        if (placement == null) {
            throw new IllegalArgumentException("Placement not found: " + placementId);
        }
        if (!"Approved".equalsIgnoreCase(placement.getStatus())) {
            throw new IllegalStateException("Company supervisor can only be recorded for an Approved placement.");
        }

        CompanySupervisor sup = store.findCompanySupervisorById(companySupervisorId);
        if (sup == null) {
            throw new IllegalArgumentException("Company Supervisor not found: " + companySupervisorId);
        }
        if (reportedName == null || reportedName.trim().isEmpty()) {
            throw new IllegalArgumentException("Reported company supervisor name cannot be empty.");
        }

        // A Company Supervisor can only be recorded for a placement at their own company.
        if (placement.getApplication() == null
                || placement.getApplication().getOpportunity() == null
                || placement.getApplication().getOpportunity().getCompany() == null) {
            throw new IllegalStateException("The placement does not have a valid company.");
        }

        if (sup.getCompany() == null
                || !placement.getApplication().getOpportunity().getCompany().getCompanyId()
                        .equals(sup.getCompany().getCompanyId())) {
            throw new IllegalArgumentException(
                    "The selected Company Supervisor does not belong to the placement's company.");
        }

        placement.recordCompanySupervisor(sup, reportedName.trim());
    }

    // 4. Student looks up their approved placement (returns null if none yet)
    public Placement getPlacementForStudent(String studentId) {
        DataStore store = DataStore.getInstance();

        for (Placement placement : store.getPlacements()) {
            if (placement.getApplication() != null && placement.getApplication().getStudent() != null &&
                placement.getApplication().getStudent().getUserId().equals(studentId)) {
                return placement;
            }
        }
        return null; // No placement found for this student
    }

    // 5. Academic supervisor gets all placements assigned to them
    public List<Placement> getPlacementsForAcademicSupervisor(String academicSupId) {
        DataStore store = DataStore.getInstance();
        List<Placement> result = new ArrayList<>();

        for (Placement placement : store.getPlacements()) {
            if (placement.getAcademicSupervisor() != null && placement.getAcademicSupervisor().getUserId().equals(academicSupId)) {
                result.add(placement);
            }
        }
        return result;
    }

    // 6. Company supervisor gets all placements assigned to them
    public List<Placement> getPlacementsForCompanySupervisor(String companySupId) {
        DataStore store = DataStore.getInstance();
        List<Placement> result = new ArrayList<>();

        for (Placement placement : store.getPlacements()) {
            if (placement.getCompanySupervisor() != null && placement.getCompanySupervisor().getUserId().equals(companySupId)) {
                result.add(placement);
            }
        }
        return result;
    } 
}
