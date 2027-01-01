package com.ooadlabexercise.boundary;

import com.ooadlabexercise.control.AcademicSupervisorController;
import com.ooadlabexercise.entity.*;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/** JavaFX boundary for the Academic Supervisor role. Rules live in the controller. */
public class AcademicSupervisorView extends Stage {
    private final AcademicSupervisorController controller;
    private final TableView<Placement> placements = new TableView<>();
    private final TableView<WeeklyReport> reports = new TableView<>();
    private final TextArea summary = new TextArea();
    private final TextArea feedback = new TextArea();
    private final ComboBox<String> status = new ComboBox<>();
    private final ComboBox<CompanySupervisor> supervisor = new ComboBox<>();
    private final TextField reportedName = new TextField();
    private final Label recorded = new Label();

    public AcademicSupervisorView(AcademicSupervisorController controller, Runnable onSwitchRole) {
        this.controller = controller;
        setTitle("Academic Supervisor Dashboard - ITMS");
        setMinWidth(950);
        setMinHeight(650);

        Label title = new Label("Academic Supervisor Dashboard");
        title.getStyleClass().add("page-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, title, spacer,
                button("Refresh Data", "secondary-button", this::refresh),
                button("Switch Role", "secondary-button", () -> { onSwitchRole.run(); close(); }));
        header.getStyleClass().add("app-header");
        header.setAlignment(Pos.CENTER_LEFT);

        column(placements, "Placement ID", Placement::getPlacementId);
        column(placements, "Student", p -> p.getApplication().getStudent().getFullName());
        column(placements, "Student ID", p -> p.getApplication().getStudent().getStudentId());
        column(placements, "Company", p -> p.getApplication().getOpportunity().getCompany().getName());
        column(placements, "Position", p -> p.getApplication().getOpportunity().getPositionTitle());
        column(placements, "Start Date", p -> String.valueOf(p.getStartDate()));
        column(reports, "Week", r -> String.valueOf(r.getWeekNumber()));
        column(reports, "Status", r -> "Submitted".equals(r.getReviewStatus()) ? "Pending" : r.getReviewStatus());
        column(reports, "Type", r -> r.getRevisionOfReportId() == null ? "Original" : "Revision");
        column(reports, "Report ID", WeeklyReport::getReportId);
        placements.setPrefHeight(150);
        reports.setPrefHeight(140);
        placements.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> showPlacement(b));
        reports.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> showReport(b));

        summary.setEditable(false);
        summary.setPromptText("Activity summary of the selected report");
        feedback.setPromptText("Enter feedback for the student");
        for (TextArea area : new TextArea[] {summary, feedback}) {
            area.setWrapText(true);
            area.setPrefRowCount(3);
        }
        status.getItems().addAll("Reviewed", "Revision Required");
        status.setPromptText("Select review status");

        supervisor.setPromptText("Select Company Supervisor account");
        supervisor.setConverter(new javafx.util.StringConverter<CompanySupervisor>() {
            public String toString(CompanySupervisor s) {
                return s == null ? "" : s.getFullName() + " (" + s.getUserId() + ")";
            }
            public CompanySupervisor fromString(String text) { return null; }
        });
        reportedName.setPromptText("Name reported by the student");

        VBox reportCard = card("Weekly Reports", reports, summary, status, feedback,
                button("Save Review", "primary-button", this::saveReview));
        recorded.getStyleClass().add("form-field-label");
        recorded.setWrapText(true);
        recorded.setMinHeight(Region.USE_PREF_SIZE);
        VBox supervisorCard = card("Company Supervisor", recorded, supervisor, reportedName,
                button("Record Company Supervisor", "primary-button", this::record));
        HBox.setHgrow(reportCard, Priority.ALWAYS);
        supervisorCard.setPrefWidth(340);

        VBox content = new VBox(12, card("My Approved Placements", placements),
                new HBox(12, reportCard, supervisorCard));
        content.getStyleClass().add("page-content");
        content.setPadding(new Insets(12));
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("content-scroll");

        BorderPane root = new BorderPane(scroll);
        root.setTop(header);
        root.setPadding(new Insets(10));
        root.getStyleClass().add("app-root");
        Scene scene = new Scene(root, 1180, 760);
        UiTheme.apply(scene);
        setScene(scene);
        refresh();
    }

    private void refresh() {
        placements.getSelectionModel().clearSelection();
        placements.getItems().setAll(controller.getAssignedPlacements());
        showPlacement(null);
        placements.getSelectionModel().selectFirst();
    }

    private void showPlacement(Placement p) {
        reports.getSelectionModel().clearSelection();
        reports.setItems(p == null ? FXCollections.observableArrayList()
                : FXCollections.observableArrayList(controller.getWeeklyReports(p.getPlacementId())));
        showReport(null);
        if (p == null) {
            supervisor.getItems().clear();
        } else {
            supervisor.getItems().setAll(controller.getCompanySupervisorsForPlacement(p.getPlacementId()));
        }
        supervisor.setValue(p == null ? null : p.getCompanySupervisor());
        reportedName.clear();
        recorded.setText(p == null || p.getCompanySupervisor() == null ? "Not recorded yet"
                : "Recorded: " + p.getCompanySupervisor().getFullName()
                  + "\nReported name: " + p.getReportedCompanySupervisorName());
    }

    private void showReport(WeeklyReport r) {
        summary.setText(r == null ? "" : r.getActivitySummary());
        feedback.setText(r == null ? "" : r.getFeedbackNote());
        status.setValue(r == null || "Submitted".equals(r.getReviewStatus()) ? null : r.getReviewStatus());
    }

    private void saveReview() {
        Placement p = placements.getSelectionModel().getSelectedItem();
        WeeklyReport r = reports.getSelectionModel().getSelectedItem();
        if (p == null || r == null || status.getValue() == null) {
            message("Select a report and a review status first.");
            return;
        }
        controller.reviewWeeklyReport(p.getPlacementId(), r.getReportId(), status.getValue(), feedback.getText());
        showPlacement(p);
        reports.refresh();
        message("Review saved.");
    }

    private void record() {
        Placement p = placements.getSelectionModel().getSelectedItem();
        if (p == null || supervisor.getValue() == null) {
            message("Select a placement and a Company Supervisor first.");
            return;
        }
        controller.recordCompanySupervisor(p.getPlacementId(), supervisor.getValue().getUserId(), reportedName.getText());
        showPlacement(p);
        message("Company Supervisor recorded.");
    }

    // Every button shows the controller's error message instead of crashing
    private Button button(String text, String style, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add(style);
        b.setOnAction(e -> {
            try { action.run(); } catch (RuntimeException ex) { message(ex.getMessage()); }
        });
        return b;
    }

    private VBox card(String heading, javafx.scene.Node... nodes) {
        Label label = new Label(heading);
        label.getStyleClass().add("section-heading");
        VBox box = new VBox(8, label);
        box.getChildren().addAll(nodes);
        box.getStyleClass().add("form-card");
        return box;
    }

    private <T> void column(TableView<T> table, String title, Function<T, String> value) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(row -> new SimpleStringProperty(value.apply(row.getValue())));
        table.getColumns().add(c);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        if (!table.getStyleClass().contains("data-table")) table.getStyleClass().add("data-table");
    }

    private void message(String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(this);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }
}
