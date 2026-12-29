package com.ooadlabexercise;

import com.ooadlabexercise.boundary.CompanySupervisorView;
import com.ooadlabexercise.control.CompanySupervisorController;
import com.ooadlabexercise.control.PlacementController;
import com.ooadlabexercise.control.SessionController;
import com.ooadlabexercise.demo.CompanySupervisorSampleData;
import javafx.application.Application;
import javafx.stage.Stage;

/** Standalone launcher for the Company Supervisor module demonstration. */
public class CompanySupervisorDemo extends Application {
    @Override
    public void start(Stage primaryStage) {
        CompanySupervisorSampleData.load();

        SessionController sessionController = new SessionController();
        sessionController.selectSampleAccount("CS-001");

        PlacementController placementController = new PlacementController();
        CompanySupervisorController companySupervisorController =
                new CompanySupervisorController(sessionController, placementController);

        CompanySupervisorView view = new CompanySupervisorView(companySupervisorController);
        view.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
