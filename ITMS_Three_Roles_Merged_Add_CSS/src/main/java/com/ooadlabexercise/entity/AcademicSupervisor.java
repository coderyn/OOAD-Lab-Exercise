package com.ooadlabexercise.entity;

/** Supporting account entity used by placement assignment and CS placement details.
 *  The Academic Supervisor user interface is not part of this integration yet.
 */
public class AcademicSupervisor extends Person {
    private final String staffId;
    private String department;

    public AcademicSupervisor(String userId, String fullName, String email,
                              String staffId, String department) {
        super(userId, fullName, email, "Academic Supervisor");
        this.staffId = staffId;
        this.department = department;
    }

    public String getStaffId() {
        return staffId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String getRoleDescription() {
        return "Academic Supervisor access: review weekly reports, provide feedback and record Company Supervisors.";
    }
}
