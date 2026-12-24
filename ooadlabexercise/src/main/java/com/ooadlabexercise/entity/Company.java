package com.ooadlabexercise.entity;
import java.util.ArrayList;
import java.util.List;

public class Company {
    private String companyId;
    private String name;
    private String industry;
    private String address;
    private List<Opportunity> opportunities;

    public Company(String companyId, String name, String industry, String address) {
        this.companyId = companyId;
        this.name = name;
        this.industry = industry;
        this.address = address;
        this.opportunities = new ArrayList<>();
    }

    public String getCompanyId() {
        return companyId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<Opportunity> getOpportunities() {
        return opportunities;
    }

    public void addOpportunity(Opportunity opp) {
        if (opp != null && !opportunities.contains(opp)) {
            opportunities.add(opp);
        }
    }

    // Helps Swing dropdowns (JComboBox) show the company name cleanly
    @Override
    public String toString() {
        return name;
    }
}