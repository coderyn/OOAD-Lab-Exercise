package com.ooadlabexercise.entity;

/** Student account used by the ITMS sample application. */
public class Student extends Person {
    private final String studentId;
    private String programme;

    public Student(String userId, String fullName, String email,
                   String studentId, String programme) {
        super(userId, fullName, email, "Student");
        this.studentId = requireText(studentId, "Student ID");
        this.programme = requireText(programme, "Programme");
    }

    public String getStudentId() { return studentId; }
    public String getProgramme() { return programme; }
    public void setProgramme(String programme) {
        this.programme = requireText(programme, "Programme");
    }

    public boolean hasApprovedPlacement() {
        for (Placement placement : com.ooadlabexercise.data.DataStore.getInstance().getPlacements()) {
            if (placement.getApplication() != null
                    && placement.getApplication().getStudent() == this
                    && "Approved".equalsIgnoreCase(placement.getStatus())) {
                return true;
            }
        }
        return false;
    }

    public boolean canApply() { return !hasApprovedPlacement(); }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        return value.trim();
    }
}
