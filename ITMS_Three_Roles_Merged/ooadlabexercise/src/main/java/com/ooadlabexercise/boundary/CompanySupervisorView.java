package com.ooadlabexercise.boundary;

import com.ooadlabexercise.control.CompanySupervisorController;
import com.ooadlabexercise.entity.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/** JavaFX boundary for the Company Supervisor role. */
public class CompanySupervisorView extends Stage {
    private final CompanySupervisorController controller;
    private final Runnable onSwitchRole;

    private TableView<Placement> placementTable;
    private TableView<Company> companyTable;
    private TableView<Opportunity> opportunityTable;
    private TableView<Application> applicationTable;
    private TableView<AcademicSupervisor> academicSupervisorTable;

    private Spinner<Integer> workScore;
    private Spinner<Integer> professionalismScore;
    private Spinner<Integer> communicationScore;
    private TextArea commentArea;
    private TextArea evaluationDetailsArea;
    private Label selectedPlacementLabel;
    private Button submitButton;
    private Button viewEvaluationButton;
    private Button viewPlacementButton;

    public CompanySupervisorView(CompanySupervisorController controller) {
        this(controller, null);
    }

    public CompanySupervisorView(CompanySupervisorController controller, Runnable onSwitchRole) {
        if (controller == null) throw new IllegalArgumentException("CompanySupervisorController is required.");
        this.controller = controller;
        this.onSwitchRole = onSwitchRole;
        setTitle("Company Supervisor Dashboard - ITMS");
        setMinWidth(980);
        setMinHeight(680);
        setScene(new Scene(buildRoot(), 1120, 760));
        showAssignedInterns();
        showCompanies();
        showOpportunities();
        showApplications();
        showAcademicSupervisors();
    }

    private BorderPane buildRoot() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(14));

        Label title = new Label("Company Supervisor Dashboard");
        title.setStyle("-fx-font-size: 21px; -fx-font-weight: bold;");
        Label subtitle = new Label("View assigned interns and manage final company evaluations.");
        subtitle.setStyle("-fx-text-fill: #64748b;");
        VBox heading = new VBox(4, title, subtitle);

        Button refresh = new Button("Refresh Data");
        refresh.setOnAction(e -> refreshAll());
        Button switchRole = new Button("Switch Role");
        switchRole.setOnAction(e -> {
            close();
            if (onSwitchRole != null) {
                onSwitchRole.run();
            } else {
                showMessage("Role selection is not connected yet.");
            }
        });
        HBox top = new HBox(12, heading, new Region(), refresh, switchRole);
        HBox.setHgrow(top.getChildren().get(1), Priority.ALWAYS);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(4, 4, 14, 4));
        root.setTop(top);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
                new Tab("Assigned Interns & Evaluation", buildAssignedInternsPane()),
                new Tab("My Company", buildCompanyPane()),
                new Tab("Company Opportunities", buildOpportunityPane()),
                new Tab("Company Applications", buildApplicationPane()),
                new Tab("Academic Supervisors", buildAcademicSupervisorPane())
        );
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> refreshAll());
        root.setCenter(tabs);

        Label footer = new Label("ITMS prototype  |  Final evaluation: one submission per approved placement");
        footer.setStyle("-fx-text-fill: #64748b; -fx-padding: 10 2 0 2;");
        root.setBottom(footer);
        return root;
    }

    private VBox buildAssignedInternsPane() {
        placementTable = new TableView<>();
        placementTable.setPlaceholder(new Label("No approved placements are currently assigned to this account."));
        placementTable.getColumns().add(column("Placement ID", p -> p.getPlacementId(), 115));
        placementTable.getColumns().add(column("Student", p -> studentName(p), 170));
        placementTable.getColumns().add(column("Student ID", p -> studentId(p), 105));
        placementTable.getColumns().add(column("Company", p -> companyName(p), 160));
        placementTable.getColumns().add(column("Position", p -> positionTitle(p), 150));
        placementTable.getColumns().add(column("Start Date", p -> p.getStartDate() == null ? "-" : p.getStartDate().toString(), 105));
        placementTable.getColumns().add(column("Evaluation", p -> p.hasFinalEvaluation() ? "Submitted" : "Pending", 95));
        VBox.setVgrow(placementTable, Priority.ALWAYS);
        placementTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> updateSelectedPlacement());

        selectedPlacementLabel = new Label("Select an assigned placement to submit or view its evaluation.");
        selectedPlacementLabel.setStyle("-fx-font-weight: bold;");

        workScore = scoreSpinner();
        professionalismScore = scoreSpinner();
        communicationScore = scoreSpinner();
        commentArea = new TextArea();
        commentArea.setPromptText("Enter a short comment about the intern's overall performance...");
        commentArea.setWrapText(true);
        commentArea.setPrefRowCount(3);
        commentArea.setMaxHeight(90);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(9);
        form.addRow(0, new Label("Work performance (1–5):"), workScore);
        form.addRow(1, new Label("Professionalism (1–5):"), professionalismScore);
        form.addRow(2, new Label("Communication (1–5):"), communicationScore);
        form.add(new Label("Short comment:"), 0, 3);
        form.add(commentArea, 1, 3);
        GridPane.setHgrow(commentArea, Priority.ALWAYS);

        submitButton = new Button("Submit Final Evaluation");
        submitButton.setDefaultButton(true);
        submitButton.setOnAction(e -> submitFinalEvaluation());
        viewPlacementButton = new Button("View Approved Placement");
        viewPlacementButton.setOnAction(e -> showApprovedPlacementDetails());
        viewEvaluationButton = new Button("View Submitted Evaluation");
        viewEvaluationButton.setOnAction(e -> displaySubmittedEvaluation());
        Button clear = new Button("Clear Comment");
        clear.setOnAction(e -> commentArea.clear());
        HBox actions = new HBox(8, viewPlacementButton, submitButton, viewEvaluationButton, clear);
        actions.setAlignment(Pos.CENTER_RIGHT);

        evaluationDetailsArea = new TextArea();
        evaluationDetailsArea.setEditable(false);
        evaluationDetailsArea.setWrapText(true);
        evaluationDetailsArea.setPromptText("Submitted evaluation details will appear here.");
        evaluationDetailsArea.setPrefRowCount(4);

        VBox formBox = new VBox(9,
                new Label("Final Evaluation"), selectedPlacementLabel, form, actions,
                new Label("Submitted Evaluation Details"), evaluationDetailsArea);
        formBox.setPadding(new Insets(12));
        formBox.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #dbe3ed; -fx-border-radius: 6; -fx-background-radius: 6;");

        VBox content = new VBox(12, placementTable, formBox);
        content.setPadding(new Insets(12));
        VBox.setVgrow(placementTable, Priority.ALWAYS);
        return content;
    }

    private VBox buildCompanyPane() {
        companyTable = new TableView<>();
        companyTable.setPlaceholder(new Label("No company is linked to your assigned placements yet."));
        companyTable.getColumns().add(simpleColumn("Company ID", c -> c.getCompanyId(), 150));
        companyTable.getColumns().add(simpleColumn("Company Name", c -> c.getName(), 220));
        companyTable.getColumns().add(simpleColumn("Industry", c -> c.getIndustry(), 180));
        companyTable.getColumns().add(simpleColumn("Address", c -> c.getAddress(), 400));
        VBox.setVgrow(companyTable, Priority.ALWAYS);
        VBox box = new VBox(10, companyTable);
        box.setPadding(new Insets(12));
        return box;
    }

    private VBox buildOpportunityPane() {
        opportunityTable = new TableView<>();
        opportunityTable.setPlaceholder(new Label("No opportunities found for your assigned companies."));
        opportunityTable.getColumns().add(simpleColumn("Opportunity ID", o -> o.getOpportunityId(), 140));
        opportunityTable.getColumns().add(simpleColumn("Company", o -> o.getCompany() == null ? "-" : o.getCompany().getName(), 200));
        opportunityTable.getColumns().add(simpleColumn("Position", o -> o.getPositionTitle(), 220));
        opportunityTable.getColumns().add(simpleColumn("Capacity", o -> String.valueOf(o.getCapacity()), 100));
        opportunityTable.getColumns().add(simpleColumn("Approved", o -> String.valueOf(o.getApprovedCount()), 100));
        opportunityTable.getColumns().add(simpleColumn("Description", o -> o.getDescription(), 300));
        VBox.setVgrow(opportunityTable, Priority.ALWAYS);
        VBox box = new VBox(10, opportunityTable);
        box.setPadding(new Insets(12));
        return box;
    }

    private VBox buildApplicationPane() {
        applicationTable = new TableView<>();
        applicationTable.setPlaceholder(new Label("No applications are associated with your assigned companies."));
        applicationTable.getColumns().add(simpleColumn("Application ID", a -> a.getApplicationId(), 130));
        applicationTable.getColumns().add(simpleColumn("Student", a -> a.getStudent() == null ? "-" : a.getStudent().getFullName(), 180));
        applicationTable.getColumns().add(simpleColumn("Opportunity", a -> a.getOpportunity() == null ? "-" : a.getOpportunity().getPositionTitle(), 210));
        applicationTable.getColumns().add(simpleColumn("Status", a -> a.getStatus(), 120));
        applicationTable.getColumns().add(simpleColumn("Applied Date", a -> a.getAppliedDate() == null ? "-" : a.getAppliedDate().toString(), 140));
        VBox.setVgrow(applicationTable, Priority.ALWAYS);
        VBox box = new VBox(10, applicationTable);
        box.setPadding(new Insets(12));
        return box;
    }

    private VBox buildAcademicSupervisorPane() {
        academicSupervisorTable = new TableView<>();
        academicSupervisorTable.setPlaceholder(new Label("No Academic Supervisors are linked to your assigned placements yet."));
        academicSupervisorTable.getColumns().add(simpleColumn("Staff ID", s -> s.getStaffId(), 140));
        academicSupervisorTable.getColumns().add(simpleColumn("Name", s -> s.getFullName(), 220));
        academicSupervisorTable.getColumns().add(simpleColumn("Email", s -> s.getEmail(), 260));
        academicSupervisorTable.getColumns().add(simpleColumn("Department", s -> s.getDepartment(), 220));
        VBox.setVgrow(academicSupervisorTable, Priority.ALWAYS);
        VBox box = new VBox(10, academicSupervisorTable);
        box.setPadding(new Insets(12));
        return box;
    }

    /** Boundary operation: refresh and display the placements assigned to the current Company Supervisor. */
    public void showAssignedInterns() {
        placementTable.setItems(FXCollections.observableArrayList(
                controller.getAssignedInterns(controller.getCurrentCompanySupervisor().getUserId())));
        updateSelectedPlacement();
    }

    /** Boundary operation: show the details of the selected approved placement. */
    public void showApprovedPlacementDetails() {
        Placement selected = placementTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select an assigned intern first.");
            return;
        }
        try {
            Placement placement = controller.getApprovedPlacement(selected.getPlacementId());
            String academicName = placement.getAcademicSupervisor() == null
                    ? "Not assigned" : placement.getAcademicSupervisor().getFullName();
            String companySupervisorName = placement.getCompanySupervisor() == null
                    ? "Not recorded" : placement.getCompanySupervisor().getFullName();
            String details = "Placement ID: " + placement.getPlacementId() + "\n"
                    + "Student: " + studentName(placement) + "\n"
                    + "Student ID: " + studentId(placement) + "\n"
                    + "Company: " + companyName(placement) + "\n"
                    + "Position: " + positionTitle(placement) + "\n"
                    + "Start Date: " + placement.getStartDate() + "\n"
                    + "Status: " + placement.getStatus() + "\n"
                    + "Academic Supervisor: " + academicName + "\n"
                    + "Company Supervisor: " + companySupervisorName;
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.initOwner(this);
            alert.setTitle("Approved Placement Details");
            alert.setHeaderText("Placement " + placement.getPlacementId());
            alert.setContentText(details);
            alert.showAndWait();
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage());
        }
    }

    /** Boundary operation: display the selected placement's previously submitted evaluation. */
    public void displaySubmittedEvaluation() {
        Placement selected = placementTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select an assigned intern first.");
            return;
        }
        try {
            FinalEvaluation evaluation = controller.getFinalEvaluation(selected.getPlacementId());
            evaluationDetailsArea.setText(formatEvaluation(evaluation));
        } catch (RuntimeException ex) {
            evaluationDetailsArea.clear();
            showMessage(ex.getMessage());
        }
    }

    /** Boundary operation: submits the evaluation entered in the form. */
    public void submitFinalEvaluation() {
        Placement selected = placementTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select an assigned intern first.");
            return;
        }
        try {
            FinalEvaluation saved = controller.submitFinalEvaluation(
                    selected.getPlacementId(), workScore.getValue(), professionalismScore.getValue(),
                    communicationScore.getValue(), commentArea.getText());
            showAssignedInterns();
            placementTable.getSelectionModel().select(selected);
            evaluationDetailsArea.setText(formatEvaluation(saved));
            showMessage("Final evaluation submitted successfully. Evaluation ID: " + saved.getEvaluationId());
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage());
        }
    }

    /** Read-only information views for the current supervisor's assigned company scope. */
    public void showCompanies() {
        companyTable.setItems(FXCollections.observableArrayList(controller.getCompaniesForCurrentSupervisor()));
    }
    public void showOpportunities() {
        opportunityTable.setItems(FXCollections.observableArrayList(controller.getOpportunitiesForCurrentSupervisor()));
    }
    public void showApplications() {
        applicationTable.setItems(FXCollections.observableArrayList(controller.getApplicationsForCurrentSupervisor()));
    }
    public void showAcademicSupervisors() {
        academicSupervisorTable.setItems(FXCollections.observableArrayList(controller.getAcademicSupervisorsForCurrentSupervisor()));
    }

    public void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(this);
        alert.setTitle("Company Supervisor");
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "Operation completed." : message);
        alert.showAndWait();
    }

    private void refreshAll() {
        showAssignedInterns();
        showCompanies();
        showOpportunities();
        showApplications();
        showAcademicSupervisors();
    }

    private void updateSelectedPlacement() {
        if (placementTable == null || selectedPlacementLabel == null) return;
        Placement selected = placementTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            selectedPlacementLabel.setText("Select an assigned placement to submit or view its evaluation.");
            submitButton.setDisable(true);
            viewEvaluationButton.setDisable(true);
            viewPlacementButton.setDisable(true);
            evaluationDetailsArea.clear();
            return;
        }
        selectedPlacementLabel.setText("Selected: " + selected.getPlacementId() + " — " + studentName(selected)
                + " | " + companyName(selected) + " | " + positionTitle(selected));
        boolean submitted = selected.hasFinalEvaluation();
        viewPlacementButton.setDisable(false);
        submitButton.setDisable(submitted);
        submitButton.setText(submitted ? "Evaluation Already Submitted" : "Submit Final Evaluation");
        viewEvaluationButton.setDisable(!submitted);
        if (!submitted) evaluationDetailsArea.clear();
    }

    private Spinner<Integer> scoreSpinner() {
        Spinner<Integer> spinner = new Spinner<>(1, 5, 3);
        spinner.setEditable(false);
        spinner.setPrefWidth(100);
        return spinner;
    }

    private String formatEvaluation(FinalEvaluation e) {
        return "Evaluation ID: " + e.getEvaluationId() + "\n"
                + "Work Performance: " + e.getWorkPerformanceScore() + "/5\n"
                + "Professionalism: " + e.getProfessionalismScore() + "/5\n"
                + "Communication: " + e.getCommunicationScore() + "/5\n"
                + "Average Score: " + String.format("%.2f", e.calculateAverageScore()) + "/5\n"
                + "Submitted Date: " + e.getSubmittedDate() + "\n\n"
                + "Comment: " + e.getComment();
    }

    private String studentName(Placement p) {
        return p.getApplication() == null || p.getApplication().getStudent() == null
                ? "-" : safe(p.getApplication().getStudent().getFullName());
    }
    private String studentId(Placement p) {
        return p.getApplication() == null || p.getApplication().getStudent() == null
                ? "-" : safe(p.getApplication().getStudent().getStudentId());
    }
    private String companyName(Placement p) {
        Company c = companyOf(p);
        return c == null ? "-" : safe(c.getName());
    }
    private String positionTitle(Placement p) {
        if (p.getApplication() == null || p.getApplication().getOpportunity() == null) return "-";
        return safe(p.getApplication().getOpportunity().getPositionTitle());
    }
    private Company companyOf(Placement p) {
        return p.getApplication() == null || p.getApplication().getOpportunity() == null
                ? null : p.getApplication().getOpportunity().getCompany();
    }
    private String safe(String value) { return value == null ? "-" : value; }

    private TableColumn<Placement, String> column(String title,
            java.util.function.Function<Placement, String> getter, double width) {
        TableColumn<Placement, String> col = new TableColumn<>(title);
        col.setCellValueFactory(row -> new SimpleStringProperty(safe(getter.apply(row.getValue()))));
        col.setPrefWidth(width);
        return col;
    }

    private <T> TableColumn<T, String> simpleColumn(String title,
            java.util.function.Function<T, String> getter, double width) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(row -> new SimpleStringProperty(safe(getter.apply(row.getValue()))));
        col.setPrefWidth(width);
        return col;
    }
}
