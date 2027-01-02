package com.ooadlabexercise;

import com.ooadlabexercise.boundary.RoleSelectionView;
import com.ooadlabexercise.control.PlacementController;
import com.ooadlabexercise.control.SessionController;
import com.ooadlabexercise.demo.SampleDataLoader;
import javafx.application.Application;
import javafx.stage.Stage;

/** Launches the integrated Student, Coordinator and Company Supervisor prototype. */
public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        SampleDataLoader.load();

        SessionController sessionController = new SessionController();
        PlacementController placementController = new PlacementController();
        RoleSelectionView roleSelectionView =
                new RoleSelectionView(sessionController, placementController);
        roleSelectionView.show();
    }

    public static void main(String[] args) {
        launch(args);   
    }
}
