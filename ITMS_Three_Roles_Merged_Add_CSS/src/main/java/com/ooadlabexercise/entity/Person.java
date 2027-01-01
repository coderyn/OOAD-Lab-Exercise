package com.ooadlabexercise.entity;

public abstract class Person {
    private String userId;
    private String fullName;
    private String email;
    private String role;

    public Person(String userId, String fullName, String email, String role) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    /** Role-specific description, implemented by each Person subtype. */
    public abstract String getRoleDescription();

    @Override
    public String toString() {
        return fullName + " (" + role + ")";
    }
}
