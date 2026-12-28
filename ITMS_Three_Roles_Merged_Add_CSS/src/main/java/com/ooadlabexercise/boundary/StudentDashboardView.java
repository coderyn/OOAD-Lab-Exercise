package com.ooadlabexercise.boundary;


import com.ooadlabexercise.control.StudentController;
import com.ooadlabexercise.entity.Application;
import com.ooadlabexercise.entity.Opportunity;
import com.ooadlabexercise.entity.Placement;
import com.ooadlabexercise.entity.WeeklyReport;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;





public class StudentDashboardView extends Stage{

    private StudentController studentController;
    private Runnable onSwitchRole;

    private final ListView<Opportunity> opportunityList = new ListView<>();
    private final ListView<Application> applicationList = new ListView<>();
    private final  ListView<WeeklyReport> reportList = new ListView<>();

    private final Label opportunityDetails = new Label("Select an opportunity.");
    private final Label placementDetails = new Label();
    private final TextArea reportFeedback = new TextArea("Select a report to view feedback.");

    private final TextField weekField = new TextField();
    private final TextArea summaryArea = new TextArea();

    // Constructor
      public StudentDashboardView(StudentController studentController) {
        this(studentController, null);
    }

    public StudentDashboardView(StudentController studentController, Runnable onSwitchRole){

      this.studentController = studentController;
      this.onSwitchRole = onSwitchRole;

      setTitle("Student Dashboard");
      setMinWidth(900);
      setMinHeight(650);
      Scene scene = new Scene(buildLayout(), 1080, 740);
      UiTheme.apply(scene);
      setScene(scene);

      refreshAll();
    }

    //Main dashboard layout
    private  BorderPane buildLayout(){
      Label title = new Label("Student Dashboard");
      title.getStyleClass().add("page-title");

      Region spacer = new Region();
      HBox.setHgrow(spacer,Priority.ALWAYS);

      Button refreshButton = new Button("Refresh");
      refreshButton.getStyleClass().add("secondary-button");
      refreshButton.setOnAction(event -> refreshAll());

      Button switchRoleButton = new Button("Switch Role");
      switchRoleButton.getStyleClass().add("secondary-button");

      switchRoleButton.setOnAction(event -> {
        if (onSwitchRole!= null){
          onSwitchRole.run();
          close();
        }
        else{
          showMessage("RoleSelectionView is not connected yet.");
        }
      });

      HBox header = new HBox(10,title,spacer,refreshButton,switchRoleButton);
      header.getStyleClass().add("app-header");

      header.setAlignment(Pos.CENTER_LEFT);
      header.setPadding(new Insets(12));

      TabPane tabs = new TabPane();
      tabs.getStyleClass().add("app-tabs");

      tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

      tabs.getTabs().addAll(
        new Tab("Opportunities",buildOpportunitiesPane()),
        new Tab("My Applications",buildApplicationsPane()),
        new Tab("Weekly Reports",buildReportsPane())
      );

      tabs.getSelectionModel().selectedIndexProperty().addListener((observable, oldTab, newTab) -> refreshAll());

      BorderPane root = new BorderPane();
      root.getStyleClass().add("app-root");

      root.setTop(header);
      root.setCenter(tabs);

      return root;
    }

    //Tab 1: Browse and apply for opportunities
    private VBox buildOpportunitiesPane(){
      opportunityDetails.setWrapText(true);
      opportunityDetails.setMaxWidth(Double.MAX_VALUE);

      opportunityList.setFixedCellSize(-1);
      opportunityList.setCellFactory(list -> new javafx.scene.control.ListCell<Opportunity>() {
        private final Label titleLabel = new Label();
        private final Label slotsLabel = new Label();
        private final VBox card = new VBox(3, titleLabel, slotsLabel);
        {
          titleLabel.setWrapText(true);
          titleLabel.setMaxWidth(Double.MAX_VALUE);
          slotsLabel.setMaxWidth(Double.MAX_VALUE);
          titleLabel.getStyleClass().add("list-primary-text");
          slotsLabel.getStyleClass().add("list-secondary-text");
          card.setFillWidth(true);
          setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
          setPrefHeight(javafx.scene.control.Control.USE_COMPUTED_SIZE);
        }
        @Override
        protected void updateItem(Opportunity item, boolean empty) {
          super.updateItem(item, empty);
          if (empty || item == null) {
            setGraphic(null);
          } else {
            String company = item.getCompany() == null ? "-" : item.getCompany().getName();
            titleLabel.setText(company + " — " + item.getPositionTitle());
            slotsLabel.setText("Available slots: " + (item.getCapacity() - item.getApprovedCount()));
            titleLabel.prefWidthProperty().unbind();
            titleLabel.prefWidthProperty().bind(widthProperty().subtract(30));
            slotsLabel.prefWidthProperty().unbind();
            slotsLabel.prefWidthProperty().bind(widthProperty().subtract(30));
            setGraphic(card);
          }
        }
      });

      opportunityList.getSelectionModel().selectedItemProperty().addListener(
                    (observable, oldItem, selected) -> {

        if (selected == null){
           opportunityDetails.setText("Select an opportunity.");
        }
        else{

          opportunityDetails.setText(
            "Company: " + selected.getCompany().getName()
            + "\nPosition: " + selected.getPositionTitle()
            + "\nAvailable slots: "
            +(selected.getCapacity() - selected.getApprovedCount())
            + "\nDescription: " + selected.getDescription()
          );
        }
      });

      Button applyButton = new Button(
        "Apply for Selected Opportunity"
      );

      applyButton.getStyleClass().add("primary-button");
      applyButton.setOnAction(event ->{

        Opportunity selected = opportunityList.getSelectionModel().getSelectedItem();

        if(selected == null){
          showMessage("Please select an opportunity first.");
        }
        else{
          submitApplication(selected.getOpportunityId());
        }
      });

      VBox box = new VBox(
        12,
        new Label("Available internship opportunities"),
        opportunityList,
        opportunityDetails,
        applyButton
      );

      box.getStyleClass().add("page-content");
      opportunityDetails.getStyleClass().add("info-card");
      opportunityList.getStyleClass().add("data-list");
      box.setPadding(new Insets(15));
      VBox.setVgrow(opportunityList, Priority.ALWAYS);

      return box;
    }

    //Tab 2: view application status
    private VBox buildApplicationsPane(){

      VBox box = new VBox(
        12,
        new Label("My application status"),
        applicationList
      );

      box.getStyleClass().add("page-content");
      applicationList.getStyleClass().add("data-list");
      box.setPadding(new Insets(15));
      VBox.setVgrow(applicationList, Priority.ALWAYS);

      return box;
    }

    //Tab 3: Submit weekly reports and view feedback
    private VBox buildReportsPane(){

      placementDetails.setWrapText(true);
      placementDetails.setMaxWidth(Double.MAX_VALUE);
      // A read-only TextArea is used instead of a Label so long feedback/status text
      // wraps normally and is never replaced by JavaFX's trailing ellipsis.
      reportFeedback.setEditable(false);
      reportFeedback.setFocusTraversable(false);
      reportFeedback.setWrapText(true);
      reportFeedback.setPrefRowCount(4);
      reportFeedback.setMinHeight(92);
      reportFeedback.setPrefHeight(108);
      reportFeedback.setMaxHeight(160);
      reportFeedback.setMaxWidth(Double.MAX_VALUE);

      reportList.setPrefHeight(180);

      reportList.setCellFactory(list -> new javafx.scene.control.ListCell<WeeklyReport>() {
        @Override
        protected void updateItem(WeeklyReport item, boolean empty) {
          super.updateItem(item, empty);
          if (empty || item == null) {
            setText(null);
            setTooltip(null);
          } else {
            String revision = item.getRevisionOfReportId() == null ? "" : " (Revision)";
            setText("Week " + item.getWeekNumber() + " | " + item.getReviewStatus() + revision);
            setTooltip(new javafx.scene.control.Tooltip(
                "Week " + item.getWeekNumber() + "\nStatus: " + item.getReviewStatus()
                + "\nActivity: " + item.getActivitySummary()));
          }
        }
      });
      reportList.setFixedCellSize(-1);
      opportunityList.setFixedCellSize(-1);
      reportList.getSelectionModel().selectedItemProperty().addListener((observable, oldItem, selected) -> showReportFeedback());

      weekField.setPromptText("e.g. 1");

      summaryArea.setPromptText("Describe your weekly work and activities...");

      summaryArea.setPrefRowCount(4);
      summaryArea.setWrapText(true);

      Button submitButton = new Button("Submit New Report");
      submitButton.getStyleClass().add("primary-button");

      submitButton.setOnAction( event -> submitWeeklyReport());

      Button revisionButton = new Button("Submit Revision of Selected Report");
      revisionButton.getStyleClass().add("secondary-button");

      revisionButton.setOnAction(event -> submitReport(true));

      HBox buttons = new HBox( 10, submitButton,revisionButton);
      buttons.getStyleClass().add("action-bar");

      VBox box = new VBox(
        8,
        placementDetails,
        new Label("Week number"),
        weekField,
        new Label("Activity summary"),
        summaryArea,
        buttons,
        new Label("Report history"),
        reportList,
        reportFeedback
      );

      box.getStyleClass().add("page-content");
      placementDetails.getStyleClass().add("info-card");
      reportList.getStyleClass().add("data-list");
      reportFeedback.getStyleClass().add("feedback-area");
      box.setPadding(new Insets(15));
      VBox.setVgrow(reportList, Priority.ALWAYS);

      return box;
    }

    //Dispplay available opportunities
    public void showOpportunities(){
      opportunityList.setItems(
        FXCollections.observableArrayList(studentController.getAvailableOpportunities())
      );
    }

    //Display application status
    public void showApplicationStatus(){

      applicationList.setItems(FXCollections.observableArrayList(studentController.getStudentApplications(studentController.getCurrentStudentId())));
    }

    //submit application
    public void submitApplication(String oopId){
      try{
        studentController.applyForOpportunity(
          studentController.getCurrentStudentId(),oopId
        );
        refreshAll();

        showMessage("Application submitted successfully.");
      }
      catch(RuntimeException ex){
        showMessage(ex.getMessage());
      }
    }

    public void submitWeeklyReport() {
          submitReport(false);
        }

    //submit or revise weekly report
    private void submitReport(boolean isRevision){
      try {
          Placement placement = studentController.getCurrentPlacement();

          if(placement == null){
            showMessage(
              "Reports can only be submitted after a placement is approved."
            );
            return;
          }
          
          int weekNumber;
          String revisionOfReportId = null;

          if (isRevision){

            WeeklyReport selected = reportList.getSelectionModel().getSelectedItem();

            if (selected == null){
              showMessage(
                "Select a report marked Revision Required first."
              );
              return;
            }

            weekNumber = selected.getWeekNumber();
            revisionOfReportId = selected.getReportId();
            
          }
          else{
            weekNumber = Integer.parseInt(weekField.getText().trim());
          }

          studentController.submitWeeklyReport(
            placement.getPlacementId(),
            weekNumber,
            summaryArea.getText(),
            revisionOfReportId
          );

          weekField.clear();
          summaryArea.clear();
          refreshReports();

          showMessage(
            isRevision
            ? "Revision submitted successfully."
            : "Weekly report submitted successfully"
          );
      } 
      catch (NumberFormatException ex){
        showMessage("Please enter a valid whole week number.");
      }
      catch(RuntimeException ex){
        showMessage(ex.getMessage());
      }
      
    }

    //Display report feedback
    public void showReportFeedback(){
      WeeklyReport selected = reportList.getSelectionModel().getSelectedItem();

      if (selected == null){
        reportFeedback.setText("Select a report to view feedback.");

      }
      else{
        String feedback = selected.getFeedbackNote();
        if (feedback == null || feedback.isEmpty()){
          feedback = "No feedback yet.";
        }

        reportFeedback.setText(
          "Activity: " + selected.getActivitySummary()
          + "\nReview status: " + selected.getReviewStatus()
          + "\nFeedback: " + feedback
        );
      }
    }

    //Refresh placement and weekly reports
    private void refreshReports(){
      Placement placement = studentController.getCurrentPlacement();

      if (placement == null){
        placementDetails.setText("No approved placement yet.");
      }

      else {
        Opportunity opportunity = placement.getApplication().getOpportunity();

        placementDetails.setText(
          "Approved placement: "
          + placement.getPlacementId()
          + " | " + opportunity.getCompany().getName()
          + " | " + opportunity.getPositionTitle()
        );
      }

      reportList.setItems(
        FXCollections.observableArrayList(studentController.getWeeklyReports())

      );

      showReportFeedback();
    }

    //Refresh all dashboard information
    private void refreshAll(){
      try {
        showOpportunities();
        showApplicationStatus();
        refreshReports();
      } 

      catch(RuntimeException ex){
        showMessage(ex.getMessage());
      }
    }

    //Display success or error message
    public void showMessage(String msg){

      Alert alert = new Alert(Alert.AlertType.INFORMATION);

      if(isShowing()){
        alert.initOwner(this);
      }

      alert.setTitle("Student Notice");
      alert.setHeaderText(null);
      alert.setContentText(msg);
      alert.showAndWait();
    }
}
