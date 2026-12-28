package com.ooadlabexercise.data;

import com.ooadlabexercise.entity.*;
import java.util.ArrayList;
import java.util.List;

/** Shared in-memory repository. Singleton instance is shared by every module. */
public final class DataStore {
    private static final DataStore instance = new DataStore();

    private final List<Student> students = new ArrayList<>();
    private final List<AcademicSupervisor> academicSupervisors = new ArrayList<>();
    private final List<CompanySupervisor> companySupervisors = new ArrayList<>();
    private final List<Coordinator> coordinators = new ArrayList<>();
    private final List<Company> companies = new ArrayList<>();
    private final List<Opportunity> opportunities = new ArrayList<>();
    private final List<Application> applications = new ArrayList<>();
    private final List<Placement> placements = new ArrayList<>();

    private DataStore() { }

    public static DataStore getInstance() { return instance; }

    public void addUser(Person user) {
        if (user == null) throw new IllegalArgumentException("User cannot be null.");
        if (findUserById(user.getUserId()) != null) return;
        if (user instanceof Student) students.add((Student) user);
        else if (user instanceof AcademicSupervisor) academicSupervisors.add((AcademicSupervisor) user);
        else if (user instanceof CompanySupervisor) companySupervisors.add((CompanySupervisor) user);
        else if (user instanceof Coordinator) coordinators.add((Coordinator) user);
        else throw new IllegalArgumentException("Unsupported user role: " + user.getClass().getSimpleName());
    }

    public List<Person> getUsers() {
        List<Person> users = new ArrayList<>();
        users.addAll(students);
        users.addAll(academicSupervisors);
        users.addAll(companySupervisors);
        users.addAll(coordinators);
        return users;
    }

    public Person findUserById(String userId) {
        if (userId == null) return null;
        for (Person user : getUsers()) if (user.getUserId().equals(userId)) return user;
        return null;
    }

    public Student findStudentById(String userId) {
        Person user = findUserById(userId);
        return user instanceof Student ? (Student) user : null;
    }
    public AcademicSupervisor findAcademicSupervisorById(String userId) {
        Person user = findUserById(userId);
        return user instanceof AcademicSupervisor ? (AcademicSupervisor) user : null;
    }
    public CompanySupervisor findCompanySupervisorById(String userId) {
        Person user = findUserById(userId);
        return user instanceof CompanySupervisor ? (CompanySupervisor) user : null;
    }
    public Coordinator findCoordinatorById(String userId) {
        Person user = findUserById(userId);
        return user instanceof Coordinator ? (Coordinator) user : null;
    }

    public List<Student> getStudents() { return students; }
    public List<AcademicSupervisor> getAcademicSupervisors() { return academicSupervisors; }
    public List<CompanySupervisor> getCompanySupervisors() { return companySupervisors; }
    public List<Coordinator> getCoordinators() { return coordinators; }

    public void addCompany(Company company) {
        if (company == null) throw new IllegalArgumentException("Company cannot be null.");
        if (findCompanyById(company.getCompanyId()) == null) companies.add(company);
    }
    public List<Company> getCompanies() { return companies; }
    public Company findCompanyById(String id) {
        if (id == null) return null;
        for (Company c : companies) if (id.equals(c.getCompanyId())) return c;
        return null;
    }

    public void addOpportunity(Opportunity opportunity) {
        if (opportunity == null) throw new IllegalArgumentException("Opportunity cannot be null.");
        if (findOpportunityById(opportunity.getOpportunityId()) == null) opportunities.add(opportunity);
    }
    public List<Opportunity> getOpportunities() { return opportunities; }
    public Opportunity findOpportunityById(String id) {
        if (id == null) return null;
        for (Opportunity o : opportunities) if (id.equals(o.getOpportunityId())) return o;
        return null;
    }

    public void addApplication(Application application) {
        if (application == null) throw new IllegalArgumentException("Application cannot be null.");
        if (findApplicationById(application.getApplicationId()) == null) applications.add(application);
    }
    public List<Application> getApplications() { return applications; }
    public Application findApplicationById(String id) {
        if (id == null) return null;
        for (Application a : applications) if (id.equals(a.getApplicationId())) return a;
        return null;
    }

    public void addPlacement(Placement placement) {
        if (placement == null) throw new IllegalArgumentException("Placement cannot be null.");
        if (getPlacementById(placement.getPlacementId()) == null) placements.add(placement);
    }
    public List<Placement> getPlacements() { return placements; }
    public Placement getPlacementById(String id) {
        if (id == null) return null;
        for (Placement p : placements) if (id.equals(p.getPlacementId())) return p;
        return null;
    }
}
