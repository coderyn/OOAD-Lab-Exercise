package com.ooadlabexercise.control;

import java.util.ArrayList;
import java.util.List;

import com.ooadlabexercise.data.DataStore;
import com.ooadlabexercise.entity.Application;
import com.ooadlabexercise.entity.Opportunity;
import com.ooadlabexercise.entity.Placement;
import com.ooadlabexercise.entity.Student;
import com.ooadlabexercise.entity.WeeklyReport;

public class StudentController{
    private SessionController sessionController;
    private PlacementController placementController;

    //constructor
    public StudentController(SessionController sessionController,
                             PlacementController placementController){

           this.sessionController = sessionController;
           this.placementController = placementController;
    }

    //get current student Id
    public String getCurrentStudentId(){

        String userId = sessionController.getCurrentUserId();

        if (userId == null || DataStore.getInstance().findStudentById(userId) == null ){

            throw new IllegalStateException(
                "Please select a student account first."
            );
        }
        return userId;
    }

    //1. Browse available internship opportunity
    public List<Opportunity> getAvailableOpportunities(){
        List<Opportunity> result = new ArrayList<>();

        for (Opportunity opportunity: 
            DataStore.getInstance().getOpportunities()) {

                if (opportunity.hasAvailableSlot()){
                    result.add(opportunity);
                }
            }
        return result;
    }

    // 2. Apply for an Internship Opportunity
    public Application applyForOpportunity(String studentId,
                                           String oppId){
            checkCurrentStudent(studentId);

            DataStore store = DataStore.getInstance();
            Student student = store.findStudentById(studentId);

            if (!student.canApply()){
                throw new IllegalStateException(
                    "You already have an approved placement."
                );
            }

            Opportunity opportunity = store.findOpportunityById(oppId);

            if (opportunity == null){
                throw new IllegalArgumentException(
                    "Opportunity not found."
                );
            }

            if (!opportunity.hasAvailableSlot()){
                throw new IllegalStateException(
                    "Opportunity is full."
                );
            }

            // check duplicate application
            for (Application application: getStudentApplications(studentId)){
                
                if (application.getOpportunity().getOpportunityId().equals(oppId)
                    && (application.isPending() || "Approved".equals(application.getStatus()))){
                
                throw new IllegalStateException(
                    "You have already applied for this opportunity."
                );
            }
        }

        //Generate application Id
        int number = store.getApplications().size() + 1;

        String applicationId = "APP-" + String.format("%03d",number);
        
        while (store.findApplicationById(applicationId) != null){

            number++;

            applicationId = "APP-" + String.format("%03d",number);
        }

        Application application = new Application(
            applicationId, student,opportunity
        );

        store.addApplication(application);
        opportunity.addApplication(application);

        return application;
    }

    //3. View student's application status
    public List<Application> getStudentApplications(String studentId){
        checkCurrentStudent(studentId);

        List<Application> result= new ArrayList<> ();

        for (Application application: DataStore.getInstance().getApplications()){

            if (application.getStudent().getUserId().equals(studentId)){
                result.add(application);
            }
        }
        return result;
    }

    //4. Get Approved Placement
    public Placement getCurrentPlacement(){
        Placement placement = placementController.getPlacementForStudent(
            getCurrentStudentId()
        );

        if(placement != null && "Approved".equalsIgnoreCase(placement.getStatus())){
            return placement;
        }
        return null;
    }

    //5. View weekly reports
    public List<WeeklyReport> getWeeklyReports(){

        Placement placement = getCurrentPlacement();

        if (placement == null){
            return new ArrayList<>();
        }
        return new ArrayList<> (placement.getWeeklyReports());
    }

    //6. Submit or revise weekly report
    public WeeklyReport submitWeeklyReport(String placementId, int weekNum,
                                           String summary, String revisionOfReportId){
            Placement placement = getCurrentPlacement();

            if (placement == null || !placement.getPlacementId().equals(placementId)){
                throw new IllegalStateException(
                    "Reports require your own approved placement."
                );
            }

            if (weekNum <= 0){
                throw new IllegalArgumentException(
                    "Week number must be positive."
                );
            }

            if (summary == null || summary.trim().isEmpty()){
                throw new IllegalArgumentException(
                    "Please enter an activity summary."
                );
            }

            boolean isRevision = revisionOfReportId != null && !revisionOfReportId.trim().isEmpty();
            WeeklyReport latest = null;

            //Find the latest report for the same week
            for (WeeklyReport report: placement.getWeeklyReports()){

                if(report.getWeekNumber() == weekNum){
                    latest = report;
                }
            }

            //Validate revision
            if (isRevision){
                if (latest == null || !latest.needsRevision() || !latest.getReportId().equals(revisionOfReportId)){
                    throw new IllegalStateException(
                        "Select the latest report marked Revision Required."
                    );
                }
            }

            //check duplicate week number
            if (placement.hasReportForWeek(weekNum,isRevision)){
                throw new IllegalStateException(
                    "A report already exists for this week."
                );
            }

            int number = placement.getWeeklyReports().size() + 1;

            String reportId = placementId + "-WR-" + String.format("%03d", number);

            WeeklyReport report = new WeeklyReport(reportId,weekNum,summary,isRevision ? revisionOfReportId:null);

            placement.addWeeklyReport(report);

            return report;

    }

    //Ensure Student can only access their own records
    private void checkCurrentStudent(String studentId){

        if (!getCurrentStudentId().equals(studentId)){
            throw new IllegalArgumentException(
                "You can only access your own student records."
            );
        }
    }

}