package com.ooadlabexercise.entity;

public class WeeklyReport {

    private String reportId;
    private int weekNumber;
    private String activitySummary;
    private String reviewStatus;
    private String feedbackNote;
    private String revisionOfReportId;

    //contructor
    public WeeklyReport(String reportId, int weekNumber, 
                        String activitySummary,String revisionOfReportId){

        if (weekNumber <= 0){
            throw new IllegalStateException(
                "Week number must be positive."
            );
        }

        this.reportId = reportId;
        this.weekNumber = weekNumber;
        this.activitySummary = activitySummary.trim();
        this.reviewStatus = "Submitted";
        this.feedbackNote = "";
        this.revisionOfReportId = revisionOfReportId;
    }

    //Getters
    public String getReportId(){
        return reportId;
    }

    public int getWeekNumber(){
        return weekNumber;
    }

    public String getActivitySummary(){
        return activitySummary;
    }

    public String getReviewStatus(){
        return reviewStatus;
    }

    public String getFeedbackNote(){
        return feedbackNote;
    }

    public String getRevisionOfReportId(){
        return revisionOfReportId;
    }

    //compatibility with placement.java
    public int getWeek(){
        return  getWeekNumber();
    }

    public String getStatus(){
        return getReviewStatus();
    }

//Academic Supervisor reviews the report
    public void updateReview(String status, String feedback){

        if ("Reviewed".equalsIgnoreCase(status)){
            status = "Reviewed";
        }
        else if ("Revision Required".equalsIgnoreCase(status)){
            status = "Revision Required" ;
        }
        else {
            throw new IllegalArgumentException(
                "Invalid review status."
            );
        }

        // add short feedback
        if (feedback == null || feedback.trim().isEmpty()){
            throw  new IllegalArgumentException(
                "A short feedback note is required."
            );
        }

        this.reviewStatus = status;
        this.feedbackNote = feedback.trim();
    }

    // check whether revision is required
    public boolean needsRevision(){
        return "Revision Required".equals(reviewStatus); 
    }

    @Override
    public String toString(){

        String revision = revisionOfReportId == null 
                ? "" : "(Revision)";
        
        return  "Week" + weekNumber + " | "
                + reviewStatus + revision + " | "
                + reportId;
    }

  
}
