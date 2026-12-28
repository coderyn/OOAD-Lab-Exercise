package com.ooadlabexercise.data;

import com.ooadlabexercise.entity.Placement;
import com.ooadlabexercise.entity.AcademicSupervisor;
import com.ooadlabexercise.entity.CompanySupervisor;
import com.ooadlabexercise.entity.Application;
import com.ooadlabexercise.entity.Company;
import com.ooadlabexercise.entity.Person;
import com.ooadlabexercise.entity.Student;
import com.ooadlabexercise.entity.Opportunity;
import com.ooadlabexercise.entity.Coordinator;

import java.util.ArrayList;
import java.util.List;

public class DataStore {
    //1. Single shared instance (Singleton)
    private static DataStore instance;
    
    // 2. Shared in-memory records for the whole system
    private List<Placement> placements;
    private List<Company> companies;
    private List<Opportunity> opportunities;
    private List<Application> applications;
    private List<Person> users;

    // 3. Private constructor to prevent creating another DataStore with "new"
    private DataStore() {
        placements = new ArrayList<>();
        companies = new ArrayList<>();
        opportunities = new ArrayList<>();
        applications = new ArrayList<>();
        users = new ArrayList<>();
    }

    // 4. Global access point used by all controllers
    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // Users (polymorphism: stores all 4 roles as Person)
    public void addUser(Person user) {
        if (user != null && !users.contains(user)) {
            users.add(user);
        }
    }

    public List<Person> getUsers() {
        return users;
    }

    // Shared lookup used by role selection and module access validation.
    public Person findUserById(String userId) {
        if (userId == null) {
            return null;
        }
        for (Person user : users) {
            if (userId.equals(user.getUserId())) {
                return user;
            }
        }
        return null;
    }

    public List<Student> getStudents() {
        List<Student> students = new ArrayList<>();
        for (Person user : users) {
            if (user instanceof Student) {
                students.add((Student) user);
            }
        }
        return students;
    }

    public List<CompanySupervisor> getCompanySupervisors() {
        List<CompanySupervisor> result = new ArrayList<>();
        for (Person user : users) {
            if (user instanceof CompanySupervisor) {
                result.add((CompanySupervisor) user);
            }
        }
        return result;
    }

    public List<AcademicSupervisor> getAcademicSupervisors() {
        List<AcademicSupervisor> result = new ArrayList<>();
        for (Person user : users) {
            if (user instanceof AcademicSupervisor) {
                result.add((AcademicSupervisor) user);
            }
        }
        return result;
    }

    public List<Coordinator> getCoordinators() {
        List<Coordinator> result = new ArrayList<>();
        for (Person user : users) {
            if (user instanceof Coordinator) {
                result.add((Coordinator) user);
            }
        }
        return result;
    }

    public Student findStudentById(String userId) {
        Person user = findUserById(userId);
        return (user instanceof Student) ? (Student) user : null;
    }

    public AcademicSupervisor findAcademicSupervisorById(String userId) {
        Person user = findUserById(userId);
        return (user instanceof AcademicSupervisor) ? (AcademicSupervisor) user : null;
    }

    public CompanySupervisor findCompanySupervisorById(String userId) {
        Person user = findUserById(userId);
        return (user instanceof CompanySupervisor) ? (CompanySupervisor) user : null;
    }

    public Coordinator findCoordinatorById(String userId) {
        Person user = findUserById(userId);
        return (user instanceof Coordinator) ? (Coordinator) user : null;
    }

    // Companies
    public void addCompany(Company company) {
        if (company != null && !companies.contains(company)) {
            companies.add(company);
        }
    }

    public List<Company> getCompanies() {
        return companies;
    }

    public Company findCompanyById(String companyId) {
        for (Company company : companies) {
            if (company.getCompanyId().equals(companyId)) {
                return company;
            }
        }
        return null;
    }

    // Opportunities
    public void addOpportunity(Opportunity opportunity) {
        if (opportunity != null && !opportunities.contains(opportunity)) {
            opportunities.add(opportunity);
        }
    }

    public List<Opportunity> getOpportunities() {
        return opportunities;
    }

    public Opportunity findOpportunityById(String opportunityId) {
        for (Opportunity opportunity : opportunities) {
            if (opportunity.getOpportunityId().equals(opportunityId)) {
                return opportunity;
            }
        }
        return null;
    }

    // Applications
    public void addApplication(Application application) {
        if (application != null && !applications.contains(application)) {
            applications.add(application);
        }
    }

    public List<Application> getApplications() {
        return applications;
    }

    public Application findApplicationById(String applicationId) {
        for (Application application : applications) {
            if (application.getApplicationId().equals(applicationId)) {
                return application;
            }
        }
        return null;
    }

    // Placements
    public void addPlacement(Placement placement) {
        if (placement != null && !placements.contains(placement)) {
            placements.add(placement);
        }
    }

    public List<Placement> getPlacements() {
        return placements;
    }

    public Placement getPlacementById(String placementId) {
        for (Placement placement : placements) {
            if (placement.getPlacementId().equals(placementId)) {
                return placement;
            }
        }
        return null;
    }
}
