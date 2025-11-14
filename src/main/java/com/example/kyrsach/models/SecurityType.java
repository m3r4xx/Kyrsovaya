package com.example.kyrsach.models;

public class SecurityType {
    private int id;
    private String name;
    private String description;
    private String riskLevel;

    public SecurityType() {}

    public SecurityType(int id, String name, String description, String riskLevel) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.riskLevel = riskLevel;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    @Override
    public String toString() {
        return name + " (" + riskLevel + " риск)";
    }
}