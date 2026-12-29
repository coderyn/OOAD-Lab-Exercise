package com.ooadlabexercise.boundary;

import com.ooadlabexercise.control.CoordinatorController;
import com.ooadlabexercise.entity.AcademicSupervisor;
import com.ooadlabexercise.entity.Application;
import com.ooadlabexercise.entity.Company;
import com.ooadlabexercise.entity.Opportunity;
import com.ooadlabexercise.entity.Placement;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CoordinatorDashboardView extends Stage {
    private String selectedCompanyId;
    private String selectedOpportunityId;
    private String selectedApplicationId;
    private String selectedPlacementId;
    private String selectedAcademicSupervisorId;
    private CoordinatorController coordinatorController;

    // optional callback to rreturn to RoleSelectionView
    private Runnable onSwitchRole;

    //company tab controls
    private TableView<Company> companyTable;
    private TextField companyIdField;
    private TextField companyNameField;
    private TextField companyIndustryField;
    private TextField companyAddressField;

    // opportunity tab controls
    private TableView<Opportunity> opportunityTable;
    private TextField opportunityIdField;
    private ComboBox<Company> opportunityCompanyCombo;
    private TextField opportunityPositionTitleField;
    private TextField opportunityCapacityField;
    private TextArea opportunityDescriptionField;

    //application tab controls
    private TableView<Application> applicationTable;

    //assign academic supervisor tab controls
    private TableView<Placement> placementTable;
    private ComboBox<AcademicSupervisor> academicSupervisorCombo;

    //summary tab control
    private TextArea summaryArea;

    //simple constructor
    public CoordinatorDashboardView (CoordinatorController coordinatorController) {
        this(coordinatorController, null);
    }

    // extra constructor so Main / RoleSelectionView can wire "Switch role"
    public CoordinatorDashboardView (CoordinatorController coordinatorController, Runnable onSwitchRole) {
        this.coordinatorController = coordinatorController;
        this.onSwitchRole = onSwitchRole;

        setTitle("Industrial Training Coordinator Dashboard");
        setMinWidth(980);
        setMinHeight(640);
        Scene scene = new Scene(buildRootLayout(), 1180, 760);
        UiTheme.apply(scene);
        setScene(scene);
        refreshAll();
    }

    private BorderPane buildRootLayout() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        // top header bar
        Label titleLabel = new Label("Industrial Training Coordinator Dashboard");
        titleLabel.getStyleClass().add("page-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button switchRoleButton = new Button("Switch Role");
        switchRoleButton.getStyleClass().add("secondary-button");
        switchRoleButton.setOnAction(e -> {
            if (onSwitchRole != null) {
                onSwitchRole.run();
                close();
            } else {
                showMessage("RoleSelectionView is not connected yet.");
            }
        });

        HBox header = new HBox(10, titleLabel, spacer, switchRoleButton);
        header.getStyleClass().add("app-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 14, 8, 14));
        root.setTop(header);

        // Tabs
        TabPane tabPane = new TabPane();
        tabPane.getStyleClass().add("app-tabs");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getTabs().addAll(
                new Tab("Companies", buildCompanyPane()),
                new Tab("Opportunities", buildOpportunityPane()),
                new Tab("Applications", buildApplicationPane()),
                new Tab("Assign Supervisor", buildSupervisorPane()),
                new Tab("Summary", buildSummaryPane())
        );

        // Auto-refresh when switching tabs
        tabPane.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldTab, newTab) -> refreshAll());

        root.setCenter(tabPane);
        return root;
    }

    // ---------- Tab 1: Manage Companies ----------
    private VBox buildCompanyPane() {
        companyTable = new TableView<>();
        prepareTable(companyTable);

        TableColumn<Company, String> idCol = new TableColumn<>("Company ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getCompanyId())));
        idCol.setPrefWidth(130);

        TableColumn<Company, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getName())));
        nameCol.setPrefWidth(220);

        TableColumn<Company, String> industryCol = new TableColumn<>("Industry");
        industryCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getIndustry())));
        industryCol.setPrefWidth(180);

        TableColumn<Company, String> addressCol = new TableColumn<>("Address");
        addressCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getAddress())));
        addressCol.setPrefWidth(360);

        companyTable.getColumns().addAll(idCol, nameCol, industryCol, addressCol);
        VBox.setVgrow(companyTable, Priority.ALWAYS);

        companyTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                selectedCompanyId = selected.getCompanyId();
                companyIdField.setText(safe(selected.getCompanyId()));
                companyNameField.setText(safe(selected.getName()));
                companyIndustryField.setText(safe(selected.getIndustry()));
                companyAddressField.setText(safe(selected.getAddress()));
            }
        });

        companyIdField = new TextField();
        companyNameField = new TextField();
        companyIndustryField = new TextField();
        companyAddressField = new TextField();

        Button saveBtn = new Button("Save / Update Company");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> createOrEditCompany());
        Button clearBtn = new Button("Clear Form");
        clearBtn.getStyleClass().add("secondary-button");
        clearBtn.setOnAction(e -> clearCompanyForm());

        GridPane form = createFormGrid();
        form.getStyleClass().add("form-card");
        form.addRow(0, new Label("Company ID:"), companyIdField);
        form.addRow(1, new Label("Name:"), companyNameField);
        form.addRow(2, new Label("Industry:"), companyIndustryField);
        form.addRow(3, new Label("Address:"), companyAddressField);
        form.add(new HBox(8, saveBtn, clearBtn), 1, 4);

        VBox box = new VBox(10, companyTable, form);
        box.getStyleClass().add("page-content");
        box.setPadding(new Insets(12));
        return box;
    }

    // ---------- Tab 2: Manage Opportunities ----------
    private VBox buildOpportunityPane() {
        opportunityTable = new TableView<>();
        prepareTable(opportunityTable);

        TableColumn<Opportunity, String> idCol = new TableColumn<>("Opp ID");
        idCol.setCellValueFactory(o -> new SimpleStringProperty(safe(o.getValue().getOpportunityId())));
        idCol.setPrefWidth(95);

        TableColumn<Opportunity, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(o -> {
            Company c = o.getValue().getCompany();
            return new SimpleStringProperty(c != null ? safe(c.getName()) : "-");
        });
        companyCol.setPrefWidth(190);
        makeColumnWrap(companyCol);

        TableColumn<Opportunity, String> titleCol = new TableColumn<>("Position");
        titleCol.setCellValueFactory(o -> new SimpleStringProperty(safe(o.getValue().getPositionTitle())));
        titleCol.setPrefWidth(180);
        makeColumnWrap(titleCol);

        TableColumn<Opportunity, String> slotsCol = new TableColumn<>("Approved / Capacity");
        slotsCol.setCellValueFactory(o -> new SimpleStringProperty(
                o.getValue().getApprovedCount() + " / " + o.getValue().getCapacity()));
        slotsCol.setPrefWidth(160);

        TableColumn<Opportunity, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(o -> new SimpleStringProperty(safe(o.getValue().getDescription())));
        descCol.setPrefWidth(440);
        makeColumnWrap(descCol);

        opportunityTable.getColumns().addAll(idCol, companyCol, titleCol, slotsCol, descCol);
        VBox.setVgrow(opportunityTable, Priority.ALWAYS);

        opportunityTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                selectedOpportunityId = selected.getOpportunityId();
                opportunityIdField.setText(safe(selected.getOpportunityId()));
                opportunityPositionTitleField.setText(safe(selected.getPositionTitle()));
                opportunityCapacityField.setText(String.valueOf(selected.getCapacity()));
                opportunityDescriptionField.setText(safe(selected.getDescription()));

                if (selected.getCompany() != null) {
                    String targetId = selected.getCompany().getCompanyId();
                    for (Company c : opportunityCompanyCombo.getItems()) {
                        if (c.getCompanyId().equals(targetId)) {
                            opportunityCompanyCombo.setValue(c);
                            break;
                        }
                    }
                }
            }
        });

        opportunityIdField = new TextField();
        opportunityCompanyCombo = new ComboBox<>();
        opportunityCompanyCombo.setMaxWidth(Double.MAX_VALUE);
        opportunityPositionTitleField = new TextField();
        opportunityCapacityField = new TextField();
        opportunityDescriptionField = new TextArea();

        Button saveBtn = new Button("Save / Update Opportunity");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> createOrEditOpportunity());
        Button clearBtn = new Button("Clear Form");
        clearBtn.getStyleClass().add("secondary-button");
        clearBtn.setOnAction(e -> clearOpportunityForm());

        GridPane form = createFormGrid();
        form.getStyleClass().add("form-card");
        form.addRow(0, new Label("Opportunity ID:"), opportunityIdField);
        form.addRow(1, new Label("Company:"), opportunityCompanyCombo);
        form.addRow(2, new Label("Position Title:"), opportunityPositionTitleField);
        form.addRow(3, new Label("Capacity:"), opportunityCapacityField);
        form.addRow(4, new Label("Description:"), opportunityDescriptionField);
        form.add(new HBox(8, saveBtn, clearBtn), 1, 5);

        VBox box = new VBox(10, opportunityTable, form);
        box.getStyleClass().add("page-content");
        box.setPadding(new Insets(12));
        return box;
    }

    // ---------- Tab 3: Approve / Reject Applications ----------
    private VBox buildApplicationPane() {
        applicationTable = new TableView<>();
        prepareTable(applicationTable);

        TableColumn<Application, String> idCol = new TableColumn<>("App ID");
        idCol.setCellValueFactory(a -> new SimpleStringProperty(safe(a.getValue().getApplicationId())));
        idCol.setPrefWidth(100);

        TableColumn<Application, String> studentCol = new TableColumn<>("Student");
        studentCol.setCellValueFactory(a -> new SimpleStringProperty(
                a.getValue().getStudent() != null ? safe(a.getValue().getStudent().getFullName()) : "-"));
        studentCol.setPrefWidth(170);

        TableColumn<Application, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(a -> {
            Opportunity o = a.getValue().getOpportunity();
            return new SimpleStringProperty((o != null && o.getCompany() != null)
                    ? safe(o.getCompany().getName()) : "-");
        });
        companyCol.setPrefWidth(240);
        makeColumnWrap(companyCol);

        TableColumn<Application, String> posCol = new TableColumn<>("Position");
        posCol.setCellValueFactory(a -> {
            Opportunity o = a.getValue().getOpportunity();
            return new SimpleStringProperty(o != null ? safe(o.getPositionTitle()) : "-");
        });
        posCol.setPrefWidth(230);
        makeColumnWrap(posCol);

        TableColumn<Application, String> slotsCol = new TableColumn<>("Slots Used");
        slotsCol.setCellValueFactory(a -> {
            Opportunity o = a.getValue().getOpportunity();
            return new SimpleStringProperty(o != null ? (o.getApprovedCount() + " / " + o.getCapacity()) : "-");
        });
        slotsCol.setPrefWidth(95);

        TableColumn<Application, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(a -> new SimpleStringProperty(safe(a.getValue().getStatus())));
        statusCol.setPrefWidth(105);

        TableColumn<Application, String> dateCol = new TableColumn<>("Applied Date");
        dateCol.setCellValueFactory(a -> new SimpleStringProperty(
                a.getValue().getAppliedDate() != null ? a.getValue().getAppliedDate().toString() : "-"));
        dateCol.setPrefWidth(115);

        applicationTable.getColumns().addAll(
                idCol, studentCol, companyCol, posCol, slotsCol, statusCol, dateCol);
        VBox.setVgrow(applicationTable, Priority.ALWAYS);

        applicationTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            selectedApplicationId = (selected != null) ? selected.getApplicationId() : null;
        });

        Button approveBtn = new Button("Approve Selected");
        approveBtn.getStyleClass().add("primary-button");
        approveBtn.setOnAction(e -> approveApplication(selectedApplicationId));
        Button rejectBtn = new Button("Reject Selected");
        rejectBtn.getStyleClass().add("danger-button");
        rejectBtn.setOnAction(e -> rejectApplication(selectedApplicationId));

        HBox buttons = new HBox(8, approveBtn, rejectBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox box = new VBox(10, applicationTable, buttons);
        box.getStyleClass().add("page-content");
        box.setPadding(new Insets(12));
        return box;
    }

    // ---------- Tab 4: Assign Academic Supervisor ----------
    private VBox buildSupervisorPane() {
        placementTable = new TableView<>();
        prepareTable(placementTable);

        TableColumn<Placement, String> idCol = new TableColumn<>("Placement ID");
        idCol.setCellValueFactory(p -> new SimpleStringProperty(safe(p.getValue().getPlacementId())));
        idCol.setPrefWidth(120);

        TableColumn<Placement, String> studentCol = new TableColumn<>("Student");
        studentCol.setCellValueFactory(p -> {
            Application a = p.getValue().getApplication();
            return new SimpleStringProperty((a != null && a.getStudent() != null)
                    ? safe(a.getStudent().getFullName()) : "-");
        });
        studentCol.setPrefWidth(180);

        TableColumn<Placement, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(p -> {
            Application a = p.getValue().getApplication();
            Opportunity o = (a != null) ? a.getOpportunity() : null;
            return new SimpleStringProperty((o != null && o.getCompany() != null)
                    ? safe(o.getCompany().getName()) : "-");
        });
        companyCol.setPrefWidth(240);
        makeColumnWrap(companyCol);

        TableColumn<Placement, String> posCol = new TableColumn<>("Position");
        posCol.setCellValueFactory(p -> {
            Application a = p.getValue().getApplication();
            Opportunity o = (a != null) ? a.getOpportunity() : null;
            return new SimpleStringProperty(o != null ? safe(o.getPositionTitle()) : "-");
        });
        posCol.setPrefWidth(230);
        makeColumnWrap(posCol);

        TableColumn<Placement, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(p -> new SimpleStringProperty(safe(p.getValue().getStatus())));
        statusCol.setPrefWidth(100);

        TableColumn<Placement, String> supCol = new TableColumn<>("Academic Supervisor");
        supCol.setCellValueFactory(p -> new SimpleStringProperty(
                p.getValue().getAcademicSupervisor() != null
                        ? safe(p.getValue().getAcademicSupervisor().getFullName())
                        : "Unassigned"));
        supCol.setPrefWidth(180);

        placementTable.getColumns().addAll(idCol, studentCol, companyCol, posCol, statusCol, supCol);
        VBox.setVgrow(placementTable, Priority.ALWAYS);

        placementTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            selectedPlacementId = (selected != null) ? selected.getPlacementId() : null;
        });

        academicSupervisorCombo = new ComboBox<>();
        academicSupervisorCombo.setPrefWidth(250);

        Button assignBtn = new Button("Assign Supervisor");
        assignBtn.getStyleClass().add("primary-button");
        assignBtn.setOnAction(e -> {
            AcademicSupervisor sup = academicSupervisorCombo.getValue();
            selectedAcademicSupervisorId = (sup != null) ? sup.getUserId() : null;
            assignAcademicSupervisor(selectedPlacementId, selectedAcademicSupervisorId);
        });

        HBox controls = new HBox(10, new Label("Academic Supervisor:"), academicSupervisorCombo, assignBtn);
        controls.setAlignment(Pos.CENTER_RIGHT);

        VBox box = new VBox(10, placementTable, controls);
        box.getStyleClass().add("page-content");
        box.setPadding(new Insets(12));
        return box;
    }

    // ---------- Tab 5: Summary ----------
    private VBox buildSummaryPane() {
        summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.getStyleClass().add("summary-area");
        VBox.setVgrow(summaryArea, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh Summary");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> refreshSummary());

        HBox bottom = new HBox(refreshBtn);
        bottom.setAlignment(Pos.CENTER_RIGHT);

        VBox box = new VBox(10, summaryArea, bottom);
        box.getStyleClass().add("page-content");
        box.setPadding(new Insets(15));
        return box;
    }

    // ---------- UML Boundary Operations ----------
    public void createOrEditCompany() {
        try {
            Company saved = coordinatorController.createOrEditCompany(
                    companyIdField.getText(),
                    companyNameField.getText(),
                    companyIndustryField.getText(),
                    companyAddressField.getText());
            selectedCompanyId = saved.getCompanyId();
            refreshAll();
            showMessage("Company saved: " + saved.getName());
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage());
        }
    }

    public void createOrEditOpportunity() {
        Company company = opportunityCompanyCombo.getValue();

        if (company == null) {
            showMessage("Please create and select a company first.");
            return;
        }

        int capacity;
        try {
            capacity = Integer.parseInt(opportunityCapacityField.getText().trim());
        } catch (NumberFormatException ex) {
            showMessage("Capacity must be a valid whole number.");
            return;
        }

        try {
            // Check whether opportunity already exists
            boolean isNew = coordinatorController.getOpportunities().stream()
                    .noneMatch(o -> o.getOpportunityId().equals(opportunityIdField.getText().trim()));

            Opportunity saved = coordinatorController.createOrEditOpportunity(
                    opportunityIdField.getText(),
                    opportunityPositionTitleField.getText(),
                    capacity,
                    opportunityDescriptionField.getText(),
                    company.getCompanyId());

            selectedOpportunityId = saved.getOpportunityId();
            refreshAll();

            if (isNew) {
                showMessage("Opportunity added successfully: " + saved.getPositionTitle());
            } else {
                showMessage("Opportunity updated successfully: " + saved.getPositionTitle());
            }

        } catch (RuntimeException ex) {
            showMessage(ex.getMessage());
        }
    }

    public void approveApplication(String appId) {
        if (appId == null || appId.isEmpty()) {
            showMessage("Please select an application from the table first.");
            return;
        }
        try {
            Placement placement = coordinatorController.approveApplication(appId);
            refreshAll();
            showMessage("Application approved! Placement created: " + placement.getPlacementId());
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage());
        }
    }

    public void rejectApplication(String appId) {
        if (appId == null || appId.isEmpty()) {
            showMessage("Please select an application from the table first.");
            return;
        }
        try {
            coordinatorController.rejectApplication(appId);
            refreshAll();
            showMessage("Application rejected: " + appId);
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage());
        }
    }

    public void assignAcademicSupervisor(String placementId, String supId) {
        if (placementId == null || placementId.isEmpty()) {
            showMessage("Please select a placement from the table first.");
            return;
        }
        if (supId == null || supId.isEmpty()) {
            showMessage("Please select an academic supervisor.");
            return;
        }
        try {
            coordinatorController.assignAcademicSupervisor(placementId, supId);
            refreshAll();
            showMessage("Academic supervisor assigned to " + placementId + ".");
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage());
        }
    }

    public void refreshSummary() {
        summaryArea.setText(coordinatorController.getSummaryCounts());
    }

    public void showMessage(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(this);
        alert.setTitle("Coordinator Notice");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // ---------- Helpers ----------
    private void refreshAll() {
        refreshCompanies();
        refreshOpportunities();
        refreshApplications();
        refreshPlacements();
        refreshSummary();
    }

    private void refreshCompanies() {
        companyTable.setItems(FXCollections.observableArrayList(coordinatorController.getCompanies()));
        companyTable.refresh();

        Company prev = opportunityCompanyCombo.getValue();
        String prevId = (prev != null) ? prev.getCompanyId() : null;
        opportunityCompanyCombo.setItems(FXCollections.observableArrayList(coordinatorController.getCompanies()));
        if (prevId != null) {
            for (Company c : opportunityCompanyCombo.getItems()) {
                if (c.getCompanyId().equals(prevId)) {
                    opportunityCompanyCombo.setValue(c);
                    break;
                }
            }
        }
    }

    private void refreshOpportunities() {
        opportunityTable.setItems(FXCollections.observableArrayList(coordinatorController.getOpportunities()));
        opportunityTable.refresh();
    }

    private void refreshApplications() {
        applicationTable.setItems(FXCollections.observableArrayList(coordinatorController.getApplications()));
        applicationTable.refresh();
    }

    private void refreshPlacements() {
        placementTable.setItems(FXCollections.observableArrayList(coordinatorController.getPlacements()));
        placementTable.refresh();
        academicSupervisorCombo.setItems(FXCollections.observableArrayList(coordinatorController.getAcademicSupervisors()));
    }

    private void clearCompanyForm() {
        companyTable.getSelectionModel().clearSelection();
        selectedCompanyId = null;
        companyIdField.clear();
        companyNameField.clear();
        companyIndustryField.clear();
        companyAddressField.clear();
    }

    private void clearOpportunityForm() {
        opportunityTable.getSelectionModel().clearSelection();
        selectedOpportunityId = null;
        opportunityIdField.clear();
        opportunityPositionTitleField.clear();
        opportunityCapacityField.clear();
        opportunityDescriptionField.clear();
    }

    private GridPane createFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(8, 0, 0, 0));
        return grid;
    }

    private <T> void prepareTable(TableView<T> table) {
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(-1);
    }

    private <T> void makeColumnWrap(TableColumn<T, String> column) {
        column.setCellFactory(tc -> new javafx.scene.control.TableCell<T, String>() {
            private final Label valueLabel = new Label();
            {
                valueLabel.setWrapText(true);
                valueLabel.setMaxWidth(Double.MAX_VALUE);
                valueLabel.setTextOverrun(javafx.scene.control.OverrunStyle.CLIP);
                valueLabel.prefWidthProperty().bind(widthProperty().subtract(16));
                setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
                setPrefHeight(javafx.scene.layout.Region.USE_COMPUTED_SIZE);
                setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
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
                double available = Math.max(24, cellWidth - getInsets().getLeft() - getInsets().getRight() - 18);
                double wrappedHeight = valueLabel.prefHeight(available);
                return Math.max(super.computePrefHeight(width), wrappedHeight + getInsets().getTop() + getInsets().getBottom() + 12);
            }
        });
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}