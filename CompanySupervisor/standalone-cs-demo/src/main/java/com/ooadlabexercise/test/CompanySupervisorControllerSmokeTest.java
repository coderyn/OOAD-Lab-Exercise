package com.ooadlabexercise.test;

import com.ooadlabexercise.control.CompanySupervisorController;
import com.ooadlabexercise.control.PlacementController;
import com.ooadlabexercise.control.SessionController;
import com.ooadlabexercise.data.DataStore;
import com.ooadlabexercise.demo.CompanySupervisorSampleData;
import com.ooadlabexercise.entity.FinalEvaluation;
import com.ooadlabexercise.entity.Placement;
import java.util.List;

/** Plain-Java smoke tests. Run with assertions enabled or execute this main method. */
public final class CompanySupervisorControllerSmokeTest {
    private CompanySupervisorControllerSmokeTest() { }

    public static void main(String[] args) {
        CompanySupervisorSampleData.load();
        SessionController session = new SessionController();
        session.selectSampleAccount("CS-001");
        CompanySupervisorController controller = new CompanySupervisorController(session, new PlacementController());

        List<Placement> assigned = controller.getAssignedInterns("CS-001");
        check(assigned.size() == 1, "CS account should see its one assigned approved placement.");
        Placement placement = assigned.get(0);

        boolean invalidScoreRejected = false;
        try {
            controller.submitFinalEvaluation(placement.getPlacementId(), 0, 4, 5, "Invalid score test.");
        } catch (IllegalArgumentException expected) {
            invalidScoreRejected = true;
        }
        check(invalidScoreRejected && !placement.hasFinalEvaluation(),
                "Invalid scores must be rejected without saving an evaluation.");

        FinalEvaluation saved = controller.submitFinalEvaluation(
                placement.getPlacementId(), 5, 4, 5, "Strong technical skills and clear communication.");
        check(saved != null && placement.hasFinalEvaluation(), "A valid final evaluation should be saved.");
        check(controller.getSubmittedEvaluation(placement.getPlacementId()) == saved,
                "The saved evaluation should be retrievable by its assigned supervisor.");

        boolean duplicateRejected = false;
        try {
            controller.submitFinalEvaluation(placement.getPlacementId(), 4, 4, 4, "Duplicate attempt.");
        } catch (IllegalStateException expected) {
            duplicateRejected = true;
        }
        check(duplicateRejected, "A second evaluation for the same placement must be rejected.");
        check(!controller.validateScores(0, 4, 4), "Scores below 1 must fail validation.");
        check(!controller.validateScores(3, 6, 4), "Scores above 5 must fail validation.");

        boolean wrongSupervisorIdRejected = false;
        try {
            controller.getAssignedInterns("CS-999");
        } catch (SecurityException expected) {
            wrongSupervisorIdRejected = true;
        }
        check(wrongSupervisorIdRejected, "A caller cannot request another supervisor's placement list.");

        session.selectSampleAccount("ST-001");
        boolean wrongRoleRejected = false;
        try {
            controller.getAssignedInterns("CS-001");
        } catch (SecurityException expected) {
            wrongRoleRejected = true;
        }
        check(wrongRoleRejected, "A non-Company-Supervisor account must not access the CS module.");

        // The same singleton reference is used throughout the application.
        check(DataStore.getInstance() == DataStore.getInstance(), "DataStore must be a Singleton.");
        System.out.println("All Company Supervisor smoke tests passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
