# ITMS – Company Supervisor Module (JavaFX)

This is a standalone runnable demonstration of the Company Supervisor part, using the same Java package names as the team's project (`com.ooadlabexercise`). It includes a small compatible domain/data layer so the CS screen can be demonstrated independently of unfinished modules.

## Requirements

- JDK 11 or later (the source is written to Java 11 language level)
- Maven 3.8+
- Internet access on the first Maven build so JavaFX dependencies can be downloaded

## Run

From this folder:

```bash
mvn clean javafx:run
```

The demo opens directly as the sample Company Supervisor account:

- User ID: `CS-001`
- Name: Jason Lee
- Assigned intern: Alyssa Tan
- Sample placement: `PL-001`

## Included Company Supervisor functions

1. View assigned interns and approved placements.
2. View selected approved placement details.
3. Submit a final evaluation with work performance, professionalism and communication scores (1–5) plus a required short comment.
4. Prevent submission when the placement is not assigned to the current supervisor, is not approved, already has an evaluation, or has invalid input.
5. View the submitted evaluation in read-only form.
6. Read-only supporting tabs for the supervisor's linked company, its opportunities and applications, and Academic Supervisors linked to their placements. These tabs derive their scope from placements recorded against the current supervisor.

## Test the business logic without launching JavaFX

The plain-Java smoke test is at:

`src/main/java/com/ooadlabexercise/test/CompanySupervisorControllerSmokeTest.java`

It checks successful submission, duplicate prevention, score validation, wrong-role access rejection, and the Singleton DataStore instance. With the project classes compiled, run:

```bash
java -cp target/classes com.ooadlabexercise.test.CompanySupervisorControllerSmokeTest
```

## Important integration notes for the team's repository

Copy/merge these CS-owned files into the team's matching packages:

- `boundary/CompanySupervisorView.java`
- `control/CompanySupervisorController.java`
- `entity/CompanySupervisor.java`
- `entity/FinalEvaluation.java`
- `demo/CompanySupervisorSampleData.java` (demo data only)

The current uploaded ZIP already contains `DataStore`, `SessionController`, `PlacementController`, `Person`, `Company`, `Opportunity` and `Placement`. The standalone demo contains compatible copies of those classes. Do **not** blindly overwrite teammates' versions. Instead merge the following required changes into the team's existing versions:

- `DataStore`: one shared Singleton instance, role-specific user collections or equivalent typed lookup, `findUserById`, `findCompanySupervisorById`, and access to the shared placement/company/opportunity/application lists.
- `Placement`: `getCompanySupervisor()`, `getFinalEvaluation()`, `hasFinalEvaluation()` and a duplicate-safe `setFinalEvaluation(FinalEvaluation)`.
- Ensure the team's `Application`, `Student`, `AcademicSupervisor`, and `WeeklyReport` expose the getters used by the CS view (`getStudent`, `getOpportunity`, `getFullName`, `getStudentId`, `getStaffId`, `getDepartment`, etc.).

The team's final role-selection flow should create the CS controller using the same shared `SessionController` and `PlacementController`, after setting the selected sample account. Example:

```java
CompanySupervisorController csController =
    new CompanySupervisorController(sessionController, placementController);
new CompanySupervisorView(csController).show();
```

The logged-in session must already contain a Company Supervisor user ID. In the integrated app, the Academic Supervisor's recorded `CompanySupervisor` association on each approved `Placement` is what makes that placement appear in this account.

## Design choices and limits

- The final evaluation is attached to `Placement`, and `Placement` allows only one evaluation.
- The UI uses JavaFX `Spinner<Integer>` controls for the three 1–5 scores; the controller validates the same rule again so it is enforced outside the UI too.
- The optional company/opportunity/application/supervisor information tabs show records linked to placements assigned to the current Company Supervisor. The supplied entity model does not include a direct Company-to-CompanySupervisor field, so the scope is derived from the supervisor's assigned placements.
- This package uses the Singleton `DataStore` shared by all controllers. It does not use Chain of Responsibility; that pattern was not selected in the group's updated design.
