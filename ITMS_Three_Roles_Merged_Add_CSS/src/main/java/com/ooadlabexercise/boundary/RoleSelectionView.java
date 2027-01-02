package com.ooadlabexercise.boundary;

import com.ooadlabexercise.control.AcademicSupervisorController;
import com.ooadlabexercise.control.CompanySupervisorController;
import com.ooadlabexercise.control.CoordinatorController;
import com.ooadlabexercise.control.PlacementController;
import com.ooadlabexercise.control.SessionController;
import com.ooadlabexercise.control.StudentController;
import com.ooadlabexercise.data.DataStore;
import com.ooadlabexercise.entity.Person;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Entry screen for the three currently integrated sample-account roles. */
public class RoleSelectionView extends Stage {
    private final SessionController sessionController;
    private final PlacementController placementController;
    private final ComboBox<Person> accountComboBox = new ComboBox<>();
    private boolean preferredMaximized;
    private boolean preferredFullScreen;
    private double preferredWidth = 1180;
    private double preferredHeight = 760;

    public RoleSelectionView(SessionController sessionController,
                             PlacementController placementController) {
        if (sessionController == null || placementController == null) {
            throw new IllegalArgumentException("SessionController and PlacementController are required.");
        }
        this.sessionController = sessionController;
        this.placementController = placementController;

        setTitle("ITMS - Select Sample Account");
        setMinWidth(620);
        setMinHeight(390);
        Scene scene = new Scene(buildLayout(), 720, 460);
        UiTheme.apply(scene);
        setScene(scene);
        refreshAccounts();
    }

    private VBox buildLayout() {
        Label kicker = new Label("INDUSTRIAL TRAINING MANAGEMENT SYSTEM");
        kicker.getStyleClass().add("selection-kicker");
        Label heading = new Label("Welcome to ITMS");
        heading.getStyleClass().add("selection-title");

        Label explanation = new Label(
                "Choose a sample account to continue to the appropriate dashboard.");
        explanation.getStyleClass().add("selection-description");
        explanation.setWrapText(true);
        accountComboBox.valueProperty().addListener((observable, oldValue, selected) -> {
            if (selected == null) {
                explanation.setText("Choose a sample account to continue to the appropriate dashboard.");
            } else {
                // Polymorphic call: the selected Person subtype supplies its own role description.
                explanation.setText(selected.getRoleDescription());
            }
        });

        accountComboBox.setPromptText("Choose a sample account");
        accountComboBox.setMaxWidth(Double.MAX_VALUE);
        // Keep this screen's account popup compact so all roles fit without scrolling.
        accountComboBox.setCellFactory(listView -> new ListCell<Person>() {
            {
                setStyle("-fx-min-height: 32px; -fx-pref-height: 32px; "
                        + "-fx-max-height: 32px; -fx-padding: 4 12 4 12;");
            }

            @Override
            protected void updateItem(Person person, boolean empty) {
                super.updateItem(person, empty);
                setText(empty || person == null ? null : person.toString());
            }
        });
        VBox.setVgrow(accountComboBox, Priority.NEVER);

        Button continueButton = new Button("Continue");
        continueButton.setDefaultButton(true);
        continueButton.getStyleClass().add("primary-button");
        continueButton.setOnAction(event -> openSelectedDashboard());

        VBox card = new VBox(14, kicker, heading, explanation, accountComboBox, continueButton);
        card.getStyleClass().add("selection-card");
        card.setMaxWidth(500);
        continueButton.setMaxWidth(Double.MAX_VALUE);

        VBox layout = new VBox(card);
        layout.getStyleClass().add("selection-screen");
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(34));
        return layout;
    }

    private void refreshAccounts() {
        List<Person> supportedAccounts = new ArrayList<>();
        for (Person person : DataStore.getInstance().getUsers()) {
            String role = person.getRole();
            if ("Student".equals(role)
                    || "Coordinator".equals(role)
                    || "Company Supervisor".equals(role)
                    || "Academic Supervisor".equals(role)) {
                supportedAccounts.add(person);
            }
        }
        // Sort only the displayed account list; the shared DataStore order is unchanged.
        supportedAccounts.sort(Comparator.comparingInt(person -> getRoleDisplayOrder(person.getRole())));
        accountComboBox.setItems(FXCollections.observableArrayList(supportedAccounts));
        accountComboBox.setVisibleRowCount(Math.max(1, supportedAccounts.size()));
        if (!supportedAccounts.isEmpty()) {
            accountComboBox.getSelectionModel().selectFirst();
        }
    }

    private int getRoleDisplayOrder(String role) {
        if ("Student".equals(role)) {
            return 0;
        }
        if ("Academic Supervisor".equals(role)) {
            return 1;
        }
        if ("Company Supervisor".equals(role)) {
            return 2;
        }
        if ("Coordinator".equals(role)) {
            return 3;
        }
        return Integer.MAX_VALUE;
    }

    private void openSelectedDashboard() {
        Person selected = accountComboBox.getValue();
        if (selected == null) {
            showError("Please select a sample account.");
            return;
        }

        try {
            String role = sessionController.selectSampleAccount(selected.getUserId());
            if ("Student".equals(role)) {
                StudentController controller = new StudentController(sessionController, placementController);
                final Stage[] holder = new Stage[1];
                StudentDashboardView view = new StudentDashboardView(controller, () -> returnToRoleSelection(holder[0]));
                holder[0] = view;
                hide();
                showDashboard(view);
            } else if ("Coordinator".equals(role)) {
                CoordinatorController controller = new CoordinatorController(sessionController, placementController);
                final Stage[] holder = new Stage[1];
                CoordinatorDashboardView view = new CoordinatorDashboardView(controller, () -> returnToRoleSelection(holder[0]));
                holder[0] = view;
                hide();
                showDashboard(view);
            } else if ("Company Supervisor".equals(role)) {
                CompanySupervisorController controller =
                        new CompanySupervisorController(sessionController, placementController);
                final Stage[] holder = new Stage[1];
                CompanySupervisorView view = new CompanySupervisorView(controller, () -> returnToRoleSelection(holder[0]));
                holder[0] = view;
                hide();
                showDashboard(view);
            } else if ("Academic Supervisor".equals(role)) {
                AcademicSupervisorController controller =
                        new AcademicSupervisorController(sessionController, placementController);
                final Stage[] holder = new Stage[1];
                AcademicSupervisorView view = new AcademicSupervisorView(controller, () -> returnToRoleSelection(holder[0]));
                holder[0] = view;
                hide();
                showDashboard(view);
            } else {
                showError("This role's dashboard has not been integrated yet.");
            }
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }


    private void returnToRoleSelection(Stage currentDashboard) {
        preferredFullScreen = currentDashboard.isFullScreen();
        preferredMaximized = currentDashboard.isMaximized();
        if (!preferredFullScreen && !preferredMaximized) {
            preferredWidth = currentDashboard.getWidth();
            preferredHeight = currentDashboard.getHeight();
        }
        sessionController.clearSession();
        show();
        applyPreferredWindowState(this);
    }

    private void showDashboard(Stage dashboard) {
        dashboard.show();
        applyPreferredWindowState(dashboard);
    }

    private void applyPreferredWindowState(Stage stage) {
        if (preferredFullScreen) {
            stage.setFullScreen(true);
        } else if (preferredMaximized) {
            stage.setMaximized(true);
        } else {
            stage.setWidth(Math.max(stage.getMinWidth(), preferredWidth));
            stage.setHeight(Math.max(stage.getMinHeight(), preferredHeight));
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(this);
        alert.setTitle("ITMS");
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "Unable to open the selected account." : message);
        alert.showAndWait();
    }
}
