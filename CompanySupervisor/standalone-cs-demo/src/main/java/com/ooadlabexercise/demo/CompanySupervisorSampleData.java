package com.ooadlabexercise.demo;

import com.ooadlabexercise.control.PlacementController;
import com.ooadlabexercise.data.DataStore;
import com.ooadlabexercise.entity.*;
import java.time.LocalDate;

/** Loads deterministic sample records for running and demonstrating the CS module. */
public final class CompanySupervisorSampleData {
    private CompanySupervisorSampleData() { }

    public static void load() {
        DataStore store = DataStore.getInstance();
        if (store.findCompanySupervisorById("CS-001") != null) return;

        Company company = new Company("COM-001", "Northstar Digital Sdn. Bhd.",
                "Information Technology", "Petaling Jaya, Selangor");
        store.addCompany(company);

        Opportunity opportunity = new Opportunity("OP-001", "Software Developer Intern",
                3, "Assist with Java application development and software testing.", company);
        store.addOpportunity(opportunity);
        company.addOpportunity(opportunity);

        Student student = new Student("ST-001", "Alyssa Tan", "alyssa.tan@example.edu.my",
                "STU-2026001", "Bachelor of Computer Science");
        Student secondStudent = new Student("ST-002", "Daniel Lim", "daniel.lim@example.edu.my",
                "STU-2026002", "Bachelor of Information Technology");
        AcademicSupervisor academicSupervisor = new AcademicSupervisor("AS-001", "Dr. Rachel Wong",
                "rachel.wong@example.edu.my", "STAFF-001", "Faculty of Computing and Informatics");
        CompanySupervisor companySupervisor = new CompanySupervisor("CS-001", "Jason Lee",
                "jason.lee@northstar.example", "SUP-001", "Technical Team Lead");
        store.addUser(student);
        store.addUser(secondStudent);
        store.addUser(academicSupervisor);
        store.addUser(companySupervisor);

        Application approvedApplication = new Application("APP-001", student, opportunity,
                "Approved", LocalDate.now().minusDays(25));
        Application pendingApplication = new Application("APP-002", secondStudent, opportunity,
                "Pending", LocalDate.now().minusDays(4));
        store.addApplication(approvedApplication);
        store.addApplication(pendingApplication);
        opportunity.addApplication(approvedApplication);
        opportunity.addApplication(pendingApplication);

        PlacementController placementController = new PlacementController();
        Placement placement = placementController.createPlacementFromApplication(approvedApplication);
        placement.assignAcademicSupervisor(academicSupervisor);
        placement.recordCompanySupervisor(companySupervisor, companySupervisor.getFullName());
    }
}
