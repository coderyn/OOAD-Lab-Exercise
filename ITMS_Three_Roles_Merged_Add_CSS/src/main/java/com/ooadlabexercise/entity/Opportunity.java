package com.ooadlabexercise.entity;
import java.util.ArrayList;
import java.util.List;

public class Opportunity {
    private String opportunityId;
    private String positionTitle;
    private int capacity;
    private String description;
    private Company company;
    private List<Application> applications;

    public Opportunity(String opportunityId, String positionTitle,
                       int capacity, String description, Company company) {
        this.opportunityId = opportunityId;
        this.positionTitle = positionTitle;
        this.capacity = capacity;
        this.description = description;
        this.company = company;
        this.applications = new ArrayList<>();
    }

    public String getOpportunityId() {
        return opportunityId;
    }

    public String getPositionTitle() {
        return positionTitle;
    }

    public void setPositionTitle(String title) {
        this.positionTitle = title;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String desc) {
        this.description = desc;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public Company getCompany() {
        return company;
    }

    public List<Application> getApplications() {
        return applications;
    }

    public void addApplication(Application application) {
        if (application != null && !applications.contains(application)) {
            applications.add(application);
        }
    }

    // Counts how many applications for this opportunity are "Approved"
    public int getApprovedCount() {
        int count = 0;
        for (Application application : applications) {
            if ("Approved".equalsIgnoreCase(application.getStatus())) {
                count++;
            }
        }
        return count;
    }

    // True if approved count is still below capacity
    public boolean hasAvailableSlot() {
        return getApprovedCount() < capacity;
    }

    @Override
    public String toString() {
        return opportunityId + " - " + positionTitle;
    }
}