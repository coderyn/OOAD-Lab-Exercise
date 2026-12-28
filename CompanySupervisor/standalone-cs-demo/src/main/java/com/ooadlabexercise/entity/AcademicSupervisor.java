package com.ooadlabexercise.entity;

public class AcademicSupervisor extends Person {
    private final String staffId;
    private String department;

    public AcademicSupervisor(String userId, String fullName, String email,
                              String staffId, String department) {
        super(userId, fullName, email, "Academic Supervisor");
        this.staffId = staffId;
        this.department = department;
    }

    public String getStaffId() { return staffId; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
