package com.ooadlabexercise.entity;

public class Coordinator extends Person{
    private String coordinatorId;
    private String office;

    public Coordinator(String userId, String fullName, String email, String coordinatorId, String office) {
        super(userId, fullName, email, "Coordinator");
        this.coordinatorId = coordinatorId;
        this.office = office;
    }

    public String getCoordinatorId() {
        return coordinatorId;
    }

    public void setCoordinatorId(String coordinatorId) {
        this.coordinatorId = coordinatorId;
    }

    public String getOffice() {
        return office;
    }

    public void setOffice(String office) {
        this.office = office;
    }

    @Override
    public String getRoleDescription() {
        return "Coordinator access: manage companies and opportunities, process applications and assign Academic Supervisors.";
    }
}
