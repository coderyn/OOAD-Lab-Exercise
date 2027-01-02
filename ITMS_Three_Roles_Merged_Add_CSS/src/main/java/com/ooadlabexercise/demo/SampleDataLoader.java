package com.ooadlabexercise.demo;

import com.ooadlabexercise.control.PlacementController;
import com.ooadlabexercise.data.DataStore;
import com.ooadlabexercise.entity.AcademicSupervisor;
import com.ooadlabexercise.entity.Application;
import com.ooadlabexercise.entity.Company;
import com.ooadlabexercise.entity.CompanySupervisor;
import com.ooadlabexercise.entity.Coordinator;
import com.ooadlabexercise.entity.Opportunity;
import com.ooadlabexercise.entity.Placement;
import com.ooadlabexercise.entity.Student;
import com.ooadlabexercise.entity.WeeklyReport;

/** Loads shared demonstration records once for the integrated three-role prototype. */
public final class SampleDataLoader {
    private SampleDataLoader() { }

    public static void load() {
        DataStore store = DataStore.getInstance();
        if (store.findUserById("ST-001") != null) {
            return;
        }

        Company companyOne = new Company(
                "COM-001", "Northstar Digital Sdn. Bhd.",
                "Information Technology", "Petaling Jaya, Selangor");
        Company companyTwo = new Company(
                "COM-002", "Vertex Systems Sdn. Bhd.",
                "Software and IT Services", "Shah Alam, Selangor");
        store.addCompany(companyOne);
        store.addCompany(companyTwo);

        Opportunity opportunityOne = new Opportunity(
                "OP-001", "Software Developer Intern", 2,
                "Assist with Java application development and software testing.", companyOne);
        Opportunity opportunityTwo = new Opportunity(
                "OP-002", "IT Support Intern", 1,
                "Assist with user support, troubleshooting and IT operations.", companyTwo);
        store.addOpportunity(opportunityOne);
        store.addOpportunity(opportunityTwo);
        companyOne.addOpportunity(opportunityOne);
        companyTwo.addOpportunity(opportunityTwo);

        Student approvedStudent = new Student(
                "ST-001", "Alyssa Tan", "alyssa.tan@example.edu.my",
                "STU-2026001", "Bachelor of Computer Science");
        Student pendingStudent = new Student(
                "ST-002", "Daniel Lim", "daniel.lim@example.edu.my",
                "STU-2026002", "Bachelor of Information Technology");
        AcademicSupervisor academicSupervisor = new AcademicSupervisor(
                "AS-001", "Dr. Rachel Wong", "rachel.wong@example.edu.my",
                "STAFF-001", "Faculty of Computing and Informatics");
        CompanySupervisor companySupervisor = new CompanySupervisor(
                "CS-001", "Jason Lee", "jason.lee@northstar.example",
                "SUP-001", "Technical Team Lead");
        companySupervisor.setCompany(companyOne);
        CompanySupervisor secondCompanySupervisor = new CompanySupervisor(
                "CS-002", "Michelle Tan", "michelle.tan@vertex.example",
                "SUP-002", "QA Team Lead");
        secondCompanySupervisor.setCompany(companyTwo);
        Coordinator coordinator = new Coordinator(
                "CO-001", "Melissa Chan", "melissa.chan@example.edu.my",
                "ITC-001", "Faculty of Computing and Informatics");

        store.addUser(approvedStudent);
        store.addUser(pendingStudent);
        store.addUser(academicSupervisor); // Supporting account for placement assignment only.
        store.addUser(companySupervisor);
        store.addUser(secondCompanySupervisor);
        store.addUser(coordinator);

        Application approvedApplication = new Application(
                "APP-001", approvedStudent, opportunityOne);
        approvedApplication.approve();
        Application pendingApplicationOne = new Application(
                "APP-002", pendingStudent, opportunityOne);
        Application pendingApplicationTwo = new Application(
                "APP-003", pendingStudent, opportunityTwo);

        store.addApplication(approvedApplication);
        store.addApplication(pendingApplicationOne);
        store.addApplication(pendingApplicationTwo);
        opportunityOne.addApplication(approvedApplication);
        opportunityOne.addApplication(pendingApplicationOne);
        opportunityTwo.addApplication(pendingApplicationTwo);

        PlacementController placementController = new PlacementController();
        Placement assignedPlacement = placementController.createPlacementFromApplication(approvedApplication);
        assignedPlacement.assignAcademicSupervisor(academicSupervisor);
        // This seeded association represents the Academic Supervisor's recorded CS assignment.
        assignedPlacement.recordCompanySupervisor(companySupervisor, companySupervisor.getFullName());
        assignedPlacement.addWeeklyReport(new WeeklyReport(
                "PL-001-WR-001", 1,
                "Completed the company orientation and reviewed the development team's workflow.", null));

        // Second supervisor and student, to show that supervisors see only their own placements
        AcademicSupervisor otherSupervisor = new AcademicSupervisor(
                "AS-002", "Dr. Farid Rahman", "farid.rahman@example.edu.my",
                "STAFF-002", "Faculty of Computing and Informatics");
        Student otherStudent = new Student(
                "ST-003", "Nur Aina", "nur.aina@example.edu.my",
                "STU-2026003", "Bachelor of Computer Science");
        Opportunity opportunityThree = new Opportunity(
                "OP-003", "QA Intern", 1, "Assist with software testing.", companyTwo);
        store.addUser(otherSupervisor);
        store.addUser(otherStudent);
        store.addOpportunity(opportunityThree);
        companyTwo.addOpportunity(opportunityThree);
        Application otherApplication = new Application("APP-004", otherStudent, opportunityThree);
        otherApplication.approve();
        store.addApplication(otherApplication);
        opportunityThree.addApplication(otherApplication);
        placementController.createPlacementFromApplication(otherApplication)
                .assignAcademicSupervisor(otherSupervisor);

        // Keep a Pending application for the already-full opportunity so the
        // Coordinator can demonstrate the capacity rejection rule in the UI.
        Application fullCapacityTestApplication = new Application(
                "APP-005", pendingStudent, opportunityThree);
        store.addApplication(fullCapacityTestApplication);
        opportunityThree.addApplication(fullCapacityTestApplication);

        // Fourth student for automatic application rejection testing
        Student testStudent = new Student(
                "ST-004",
                "Ryan Lee",
                "ryan.lee@example.edu.my",
                "STU-2026004",
                "Bachelor of Computer Science"
        );

        store.addUser(testStudent);
        // Opportunity for testing automatic rejection
        Opportunity opportunityFour = new Opportunity(
                "OP-004",
                "Data Analyst Intern",
                1,
                "Assist with data analysis and reporting.",
                companyOne
        );

        store.addOpportunity(opportunityFour);
        companyOne.addOpportunity(opportunityFour);

        // Daniel Lim's application
        Application capacityTestApplicationOne = new Application(
                "APP-006",
                pendingStudent,
                opportunityFour
        );

        // Ryan Lee's application
        Application capacityTestApplicationTwo = new Application(
                "APP-007",
                testStudent,
                opportunityFour
        );

        // Register applications in DataStore
        store.addApplication(capacityTestApplicationOne);
        store.addApplication(capacityTestApplicationTwo);

        // Register applications under the opportunity
        opportunityFour.addApplication(capacityTestApplicationOne);
        opportunityFour.addApplication(capacityTestApplicationTwo);
    }
    
}
