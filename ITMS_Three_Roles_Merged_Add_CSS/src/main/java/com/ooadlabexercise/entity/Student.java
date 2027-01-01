package com.ooadlabexercise.entity;

import com.ooadlabexercise.data.DataStore;


public class Student extends Person{ // inheritance
    private String studentId;
    private String programme;

    public Student ( String userId, String fullName, 
                     String email, String studentId,
                     String programme ){
        super(userId, fullName,email, "Student");

        this.studentId = studentId;
        this.programme = programme;
    }

    public String getStudentId(){
        return studentId;
    }

    public String getProgramme(){
        return programme;
    }

    public boolean hasApprovedPlacement(){
        for (Placement placement:
                 DataStore.getInstance().getPlacements()){

            Application application = placement.getApplication();

            if (application != null
                && application.getStudent().getUserId().equals(getUserId())
                && "Approved".equalsIgnoreCase(placement.getStatus())) {

                return true;
                }
        }
        return false;
    }

    public boolean canApply(){
        return !hasApprovedPlacement();
    }

    @Override
    public String getRoleDescription() {
        return "Student access: browse internship opportunities, submit applications and weekly progress reports.";
    }
}
