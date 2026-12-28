package com.ooadlabexercise.boundary;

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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/** Entry screen for the three currently integrated sample-account roles. */
public class RoleSelectionView extends Stage {
    private final SessionController sessionController;
    private final PlacementController placementController;
    private final ComboBox<Person> accountComboBox = new ComboBox<>();

    public RoleSelectionView(SessionController sessionController,
                             PlacementController placementController) {
        if (sessionController == null || placementController == null) {
            throw new IllegalArgumentException("SessionController and PlacementController are required.");
        }
        this.sessionController = sessionController;
        this.placementController = placementController;

        setTitle("ITMS - Select Sample Account");
        setMinWidth(540);
        setMinHeight(300);
        setScene(new Scene(buildLayout(), 560, 320));
        refreshAccounts();
    }

    private VBox buildLayout() {
        Label heading = new Label("Industrial Training Management System");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label explanation = new Label(
                "Select a sample account to open the corresponding dashboard.");
        explanation.setWrapText(true);

        accountComboBox.setPromptText("Choose a sample account");
        accountComboBox.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(accountComboBox, Priority.NEVER);

        Button continueButton = new Button("Continue");
        continueButton.setDefaultButton(true);
        continueButton.setOnAction(event -> openSelectedDashboard());

        VBox layout = new VBox(14, heading, explanation, accountComboBox, continueButton);
        layout.setAlignment(Pos.CENTER_LEFT);
        layout.setPadding(new Insets(28));
        return layout;
    }

    private void refreshAccounts() {
        List<Person> supportedAccounts = new ArrayList<>();
        for (Person person : DataStore.getInstance().getUsers()) {
            String role = person.getRole();
            if ("Student".equals(role)
                    || "Coordinator".equals(role)
                    || "Company Supervisor".equals(role)) {
                supportedAccounts.add(person);
            }
        }
        accountComboBox.setItems(FXCollections.observableArrayList(supportedAccounts));
        if (!supportedAccounts.isEmpty()) {
            accountComboBox.getSelectionModel().selectFirst();
        }
    }

    private void openSelectedDashboard() {
        Person selected = accountComboBox.getValue();
        if (selected == null) {
            showError("Please select a sample account.");
            return;
        }

        try {
            String role = sessionController.selectSampleAccount(selected.getUserId());
            Runnable switchRole = () -> {
                sessionController.clearSession();
                show();
            };

            if ("Student".equals(role)) {
                StudentController controller = new StudentController(sessionController, placementController);
                StudentDashboardView view = new StudentDashboardView(controller, switchRole);
                view.show();
            } else if ("Coordinator".equals(role)) {
                CoordinatorController controller = new CoordinatorController(sessionController, placementController);
                CoordinatorDashboardView view = new CoordinatorDashboardView(controller, switchRole);
                view.show();
            } else if ("Company Supervisor".equals(role)) {
                CompanySupervisorController controller =
                        new CompanySupervisorController(sessionController, placementController);
                CompanySupervisorView view = new CompanySupervisorView(controller, switchRole);
                view.show();
            } else {
                showError("This role's dashboard has not been integrated yet.");
                return;
            }
            hide();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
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
