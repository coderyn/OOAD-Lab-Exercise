# Company Supervisor Implementation Mapping (ITMS)

This file explains how the JavaFX CS module maps to the current ITMS requirements, UML classes and Sequence Diagram 2.

| Requirement / Use Case | JavaFX Boundary | Controller operation | Entity / rule |
|---|---|---|---|
| CS-UC01 – View Assigned Interns | `CompanySupervisorView.showAssignedInterns()` | `CompanySupervisorController.getAssignedInterns(companySupId)` | `PlacementController.getPlacementsForCompanySupervisor()` returns placements linked to the logged-in Company Supervisor; only Approved placements are displayed. |
| CS-UC02 – View Approved Placement | Select a row and click **View Approved Placement** | `getApprovedPlacement(placementId)` | Rejects access unless the placement is Approved and recorded against the current Company Supervisor. |
| CS-UC03 – Submit Final Evaluation | Three 1–5 spinners, short-comment box and **Submit Final Evaluation** button | `submitFinalEvaluation(...)`, `validateEvaluationEligibility(...)`, `validateScores(...)` | `Placement.hasFinalEvaluation()` prevents a second evaluation. `Placement.setFinalEvaluation()` also rejects duplicate attachment. |
| CS-UC04 – View Submitted Evaluation | **View Submitted Evaluation** button and read-only detail area | `getFinalEvaluation(placementId)` | Reads the `FinalEvaluation` attached to the selected `Placement`; the view does not provide an edit action. |
| Shared data access / Singleton | CS controller uses the shared `DataStore` | `DataStore.getInstance()` | One application-wide DataStore instance stores the shared records. |

## Final-evaluation validation order

1. Confirm the current session belongs to a `CompanySupervisor` account.
2. Confirm the selected Placement is assigned to that account.
3. Confirm the Placement status is `Approved`.
4. Reject the request if `Placement.hasFinalEvaluation()` is already true.
5. Confirm work-performance, professionalism and communication scores are each between 1 and 5.
6. Require a non-empty short comment.
7. Create a `FinalEvaluation` and attach it to the Placement.

The order and business rules match the uploaded Sequence Diagram 2. This implementation uses the group's chosen **Singleton DataStore** design pattern; it does not introduce Chain of Responsibility handlers.

## Manual demonstration script

1. Launch the demo. It opens the `CS-001` sample account with one assigned intern.
2. Select `PL-001` and click **View Approved Placement**. Confirm the student, company, position and supervisor information.
3. Enter three scores within 1–5 and a short comment. Click **Submit Final Evaluation**.
4. Confirm a success message and an evaluation ID appear. The row's evaluation status should become `Submitted` and the submit button should become disabled.
5. Click **View Submitted Evaluation** to inspect the saved scores, average, date and comment.
6. Try submitting again (or re-enable the button for a manual edge-case test). The controller must reject a duplicate submission.
7. In the controller smoke test, a non-CS sample account is also checked and denied access.

## Scope note on the extra company information tabs

`My Company`, `Company Opportunities`, `Company Applications` and `Academic Supervisors` are read-only views carried over from the group's CS boundary draft. Their data scope is derived from the companies and Academic Supervisors connected to the current supervisor's assigned placements. The required assessed CS workflows remain the four use cases above.
