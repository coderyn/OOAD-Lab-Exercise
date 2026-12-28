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
        setMinWidth(1050);
        setMinHeight(760);
        setResizable(true);
        Scene scene = new Scene(buildRoot(), 1220, 860);
        UiTheme.apply(scene);
        setScene(scene);
        showAssignedInterns();
        showCompanies();
        showOpportunities();
        showApplications();
        showAcademicSupervisors();
    }

    private BorderPane buildRoot() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setPadding(new Insets(10));

        Label title = new Label("Company Supervisor Dashboard");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("View assigned interns and manage final company evaluations.");
        subtitle.getStyleClass().add("page-subtitle");
        VBox heading = new VBox(4, title, subtitle);

        Button refresh = new Button("Refresh Data");
        refresh.getStyleClass().add("secondary-button");
        refresh.setOnAction(e -> refreshAll());
        Button switchRole = new Button("Switch Role");
        switchRole.getStyleClass().add("secondary-button");
        switchRole.setOnAction(e -> {
            if (onSwitchRole != null) {
                onSwitchRole.run();
                close();
            } else {
                showMessage("Role selection is not connected yet.");
            }
        });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(12, heading, spacer, refresh, switchRole);
        top.getStyleClass().add("app-header");
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(4, 4, 12, 4));
        root.setTop(top);

        TabPane tabs = new TabPane();
        tabs.getStyleClass().add("app-tabs");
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
        footer.getStyleClass().add("footer-label");
        root.setBottom(footer);
        return root;
    }

    /** Assigned placements stay in a compact table; the evaluation editor and saved details sit side by side. */
    private VBox buildAssignedInternsPane() {
        placementTable = new TableView<>();
        prepareTable(placementTable);
        placementTable.setPlaceholder(new Label("No approved placements are currently assigned to this account."));
        placementTable.setPrefHeight(165);
        placementTable.setMinHeight(125);
        placementTable.getColumns().add(column("Placement ID", p -> p.getPlacementId(), 130));
        placementTable.getColumns().add(wrappedColumn("Student", p -> studentName(p), 125));
        placementTable.getColumns().add(column("Student ID", p -> studentId(p), 130));
        placementTable.getColumns().add(wrappedColumn("Company", p -> companyName(p), 205));
        placementTable.getColumns().add(wrappedColumn("Position", p -> positionTitle(p), 210));
        placementTable.getColumns().add(column("Start Date", p -> p.getStartDate() == null ? "-" : p.getStartDate().toString(), 115));
        placementTable.getColumns().add(column("Evaluation", p -> p.hasFinalEvaluation() ? "Submitted" : "Pending", 105));
        placementTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        placementTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> updateSelectedPlacement());

        selectedPlacementLabel = new Label("Select an assigned placement to submit or view its evaluation.");
        selectedPlacementLabel.getStyleClass().add("section-heading");
        selectedPlacementLabel.setWrapText(true);
        selectedPlacementLabel.setMaxWidth(Double.MAX_VALUE);

        workScore = scoreSpinner();
        professionalismScore = scoreSpinner();
        communicationScore = scoreSpinner();

        VBox scoreGrid = new VBox(7,
                scoreRow("Work performance (1–5):", workScore),
                scoreRow("Professionalism (1–5):", professionalismScore),
                scoreRow("Communication (1–5):", communicationScore));

        commentArea = new TextArea();
        commentArea.setPromptText("Enter a short comment about the intern's overall performance...");
        commentArea.setWrapText(true);
        commentArea.setPrefRowCount(3);
        commentArea.setMinHeight(72);
        commentArea.setPrefHeight(86);
        commentArea.setMaxHeight(110);
        commentArea.setMaxWidth(Double.MAX_VALUE);

        submitButton = new Button("Submit Final Evaluation");
        submitButton.getStyleClass().add("primary-button");
        submitButton.setOnAction(e -> submitFinalEvaluation());
        viewPlacementButton = new Button("View Placement");
        viewPlacementButton.getStyleClass().add("secondary-button");
        viewPlacementButton.setOnAction(e -> showApprovedPlacementDetails());
        viewEvaluationButton = new Button("View Evaluation");
        viewEvaluationButton.getStyleClass().add("secondary-button");
        viewEvaluationButton.setOnAction(e -> displaySubmittedEvaluation());
        Button clear = new Button("Clear Comment");
        clear.getStyleClass().add("secondary-button");
        clear.setOnAction(e -> commentArea.clear());

        FlowPane actions = new FlowPane(8, 8, viewPlacementButton, submitButton, viewEvaluationButton, clear);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPrefWrapLength(680);

        Label entryHeading = new Label("Final Evaluation");
        entryHeading.getStyleClass().add("section-heading");
        Label commentHeading = new Label("Short comment:");
        commentHeading.getStyleClass().add("section-heading");
        VBox entryCard = new VBox(8,
                entryHeading, selectedPlacementLabel, scoreGrid,
                commentHeading, commentArea, actions);
        entryCard.getStyleClass().add("form-card");
        entryCard.setMinWidth(0);
        HBox.setHgrow(entryCard, Priority.ALWAYS);
        entryCard.setPrefWidth(700);

        evaluationDetailsArea = new TextArea();
        evaluationDetailsArea.setEditable(false);
        evaluationDetailsArea.setWrapText(true);
        evaluationDetailsArea.setPromptText("Submitted evaluation details will appear here.");
        evaluationDetailsArea.setPrefRowCount(12);
        evaluationDetailsArea.setMinHeight(175);
        evaluationDetailsArea.setPrefHeight(190);
        Label detailsHeading = new Label("Submitted Evaluation Details");
        detailsHeading.getStyleClass().add("section-heading");
        VBox detailsCard = new VBox(10, detailsHeading, evaluationDetailsArea);
        detailsCard.getStyleClass().add("form-card");
        detailsCard.setMinWidth(300);
        detailsCard.setPrefWidth(400);
        HBox.setHgrow(detailsCard, Priority.SOMETIMES);
        VBox.setVgrow(evaluationDetailsArea, Priority.ALWAYS);

        HBox evaluationPanels = new HBox(12, entryCard, detailsCard);
        evaluationPanels.setAlignment(Pos.TOP_LEFT);

        VBox content = new VBox(12, placementTable, evaluationPanels);
        content.getStyleClass().add("page-content");
        content.setPadding(new Insets(12));
        VBox.setVgrow(evaluationPanels, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("content-scroll");
        VBox wrapper = new VBox(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return wrapper;
    }

    private VBox buildCompanyPane() {
        companyTable = new TableView<>();
        prepareTable(companyTable);
        companyTable.setPlaceholder(new Label("No company is linked to your assigned placements yet."));
        companyTable.getColumns().add(simpleColumn("Company ID", c -> c.getCompanyId(), 125));
        companyTable.getColumns().add(wrappedColumn("Company Name", c -> c.getName(), 235));
        companyTable.getColumns().add(wrappedColumn("Industry", c -> c.getIndustry(), 180));
        companyTable.getColumns().add(wrappedColumn("Address", c -> c.getAddress(), 380));
        VBox.setVgrow(companyTable, Priority.ALWAYS);
        VBox box = new VBox(10, companyTable);
        box.getStyleClass().add("page-content");
        box.setPadding(new Insets(12));
        return box;
    }

    private VBox buildOpportunityPane() {
        opportunityTable = new TableView<>();
        prepareTable(opportunityTable);
        opportunityTable.setPlaceholder(new Label("No opportunities found for your assigned companies."));
        opportunityTable.getColumns().add(simpleColumn("Opp ID", o -> o.getOpportunityId(), 90));
        opportunityTable.getColumns().add(wrappedColumn("Company", o -> o.getCompany() == null ? "-" : o.getCompany().getName(), 185));
        opportunityTable.getColumns().add(wrappedColumn("Position", o -> o.getPositionTitle(), 185));
        opportunityTable.getColumns().add(simpleColumn("Capacity", o -> String.valueOf(o.getCapacity()), 90));
        opportunityTable.getColumns().add(simpleColumn("Approved", o -> String.valueOf(o.getApprovedCount()), 90));
        opportunityTable.getColumns().add(wrappedColumn("Description", o -> o.getDescription(), 950));
        VBox.setVgrow(opportunityTable, Priority.ALWAYS);
        VBox box = new VBox(10, opportunityTable);
        box.getStyleClass().add("page-content");
        box.setPadding(new Insets(12));
        return box;
    }

    private VBox buildApplicationPane() {
        applicationTable = new TableView<>();
        prepareTable(applicationTable);
        applicationTable.setPlaceholder(new Label("No applications are associated with your assigned companies."));
        applicationTable.getColumns().add(simpleColumn("Application ID", a -> a.getApplicationId(), 125));
        applicationTable.getColumns().add(wrappedColumn("Student", a -> a.getStudent() == null ? "-" : a.getStudent().getFullName(), 175));
        applicationTable.getColumns().add(wrappedColumn("Position", a -> a.getOpportunity() == null ? "-" : a.getOpportunity().getPositionTitle(), 220));
        applicationTable.getColumns().add(simpleColumn("Status", a -> a.getStatus(), 110));
        applicationTable.getColumns().add(simpleColumn("Applied Date", a -> a.getAppliedDate() == null ? "-" : a.getAppliedDate().toString(), 135));
        VBox.setVgrow(applicationTable, Priority.ALWAYS);
        VBox box = new VBox(10, applicationTable);
        box.getStyleClass().add("page-content");
        box.setPadding(new Insets(12));
        return box;
    }

    private VBox buildAcademicSupervisorPane() {
        academicSupervisorTable = new TableView<>();
        prepareTable(academicSupervisorTable);
        academicSupervisorTable.setPlaceholder(new Label("No Academic Supervisors are linked to your assigned placements yet."));
        academicSupervisorTable.getColumns().add(simpleColumn("Staff ID", s -> s.getStaffId(), 125));
        academicSupervisorTable.getColumns().add(wrappedColumn("Name", s -> s.getFullName(), 205));
        academicSupervisorTable.getColumns().add(wrappedColumn("Email", s -> s.getEmail(), 250));
        academicSupervisorTable.getColumns().add(wrappedColumn("Department", s -> s.getDepartment(), 300));
        VBox.setVgrow(academicSupervisorTable, Priority.ALWAYS);
        VBox box = new VBox(10, academicSupervisorTable);
        box.getStyleClass().add("page-content");
        box.setPadding(new Insets(12));
        return box;
    }

    private <T> void prepareTable(TableView<T> table) {
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(-1);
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
            alert.getDialogPane().setMinWidth(540);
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

    private HBox scoreRow(String text, Spinner<Integer> spinner) {
        Label label = new Label(text);
        label.setMinWidth(175);
        label.getStyleClass().add("form-field-label");
        HBox row = new HBox(12, label, spinner);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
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

    /** Wraps long table values inside their column instead of truncating them or forcing horizontal scrolling. */
    private <T> TableColumn<T, String> wrappedColumn(String title,
            java.util.function.Function<T, String> getter, double width) {
        TableColumn<T, String> col = simpleColumn(title, getter, width);
        col.setCellFactory(tc -> new TableCell<T, String>() {
            private final Label valueLabel = new Label();
            {
                valueLabel.setWrapText(true);
                valueLabel.setMaxWidth(Double.MAX_VALUE);
                valueLabel.setTextOverrun(OverrunStyle.CLIP);
                valueLabel.prefWidthProperty().bind(widthProperty().subtract(16));
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                setPrefHeight(Region.USE_COMPUTED_SIZE);
                setMinHeight(Region.USE_PREF_SIZE);
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    valueLabel.setText(item);
                    setGraphic(valueLabel);
                    requestLayout();
                }
            }
            @Override
            protected double computePrefHeight(double width) {
                if (isEmpty() || getItem() == null) return super.computePrefHeight(width);
                double cellWidth = width > 0 ? width : getWidth();
                if (cellWidth <= 0) return super.computePrefHeight(width);
                double available = Math.max(24, cellWidth - 16);
                double wrappedHeight = valueLabel.prefHeight(available);
                return Math.max(super.computePrefHeight(width),
                        wrappedHeight + getInsets().getTop() + getInsets().getBottom());
            }
        });
        return col;
    }
}
