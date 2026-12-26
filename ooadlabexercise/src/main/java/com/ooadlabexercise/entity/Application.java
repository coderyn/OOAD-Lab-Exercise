package com.ooadlabexercise.entity;

import java.time.LocalDate;

public class Application {
    private String applicationId;
    private String status;
    private LocalDate appliedDate;
    private Student student;
    private Opportunity opportunity;

    //constructor
    public Application(String applicationId, Student student,
                       Opportunity oppurtunity) {


        this.applicationId = applicationId;
        this.student = student;
        this.opportunity = oppurtunity;
        this.status = "Pending";
        this.appliedDate = LocalDate.now();
    }

    //Getter
    public String getApplicationId(){
        return applicationId;
    }

    public String getStatus(){
        return status;
    }

    public LocalDate getAppliedDate(){
        return appliedDate;
    }

    public Student getStudent(){
        return student;
    }

    public Opportunity getOpportunity(){
        return opportunity;
    }

    //check application status
    public boolean isPending(){
        return "Pending".equals(status);
    }

    //Approve application
    public void approve(){
        changeStatus("Approved");
    }

    //Reject application
    public void reject(){
        changeStatus("Rejected");
    }

    //Cancel application
    public void cancel(){
        changeStatus("Cancelled");
    }

    private void changeStatus(String newStatus){
        if (! isPending()){
            throw new IllegalStateException(
                "Only a Pending application can change status."
            );
        }
        status = newStatus;
    }

    @Override  // display the obj text eg.APP-001 | Software Developer | Pending | 2026-12-25
    public  String toString() {
        return applicationId + " | " + opportunity.getPositionTitle() 
                + " | " + status +" | " + appliedDate;
    }
    
}
