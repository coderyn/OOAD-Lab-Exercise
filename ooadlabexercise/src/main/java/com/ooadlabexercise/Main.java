package com.ooadlabexercise;

import com.ooadlabexercise.boundary.CoordinatorDashboardView;
import com.ooadlabexercise.control.CoordinatorController;
import com.ooadlabexercise.control.PlacementController;
import com.ooadlabexercise.control.SessionController;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        // Load sample data here later (SampleDataLoader.load())

        SessionController sessionController = new SessionController();
        PlacementController placementController = new PlacementController();
        CoordinatorController coordinatorController =
                new CoordinatorController(sessionController, placementController);

        // Temporarily opens your CoordinatorDashboardView directly;
        // later replace this with RoleSelectionView!
        CoordinatorDashboardView view = new CoordinatorDashboardView(coordinatorController);
        view.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}