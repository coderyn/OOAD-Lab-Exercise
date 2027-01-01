package com.ooadlabexercise.entity;

public class CompanySupervisor extends Person {
    private final String supervisorId;
    private String jobTitle;
    private Company company;

    public CompanySupervisor(String userId, String fullName, String email,
                             String supervisorId, String jobTitle) {
        super(userId, fullName, email, "Company Supervisor");
        this.supervisorId = supervisorId;
        this.jobTitle = jobTitle;
    }

    public String getSupervisorId() { return supervisorId; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    @Override
    public String getRoleDescription() {
        return "Company Supervisor access: view assigned interns and submit or review final evaluations.";
    }
}
