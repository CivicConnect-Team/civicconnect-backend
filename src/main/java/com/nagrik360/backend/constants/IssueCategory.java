package com.nagrik360.backend.constants;

public enum IssueCategory{
    POTHOLE("Pothole/ Road Damage", "Road maintenance department"),
    WATER_LEAK("Water Leakage", "Water supply department"),
    STREETLIGHT("Streetlight Issue", "Electricity department"),
    DRAINAGE("Drainage Blockage", "Municipal corporation"),
    GARBAGE("Garbage Accumulation", "Sanitation department"),
    SEWAGE("Sewage Overflow", "Sewage department"),
    ROAD_DAMAGE("Road Damage", "Public works department"),
    TRAFFIC_SIGNAL("Traffic Signal", "Traffic police"),
    ELECTRICAL_ISSUE("Electrical Hazard", "Electricity board"),
    WATER_SUPPLY("Water Supply Issue", "Water authority"),
    PUBLIC_TOILET("Public Toilet Issue", "Municipal corporation"),
    PARKS_GARDENS("Parks & Gardens", "Horticulture department"),
    PUBLIC_TRANSPORT("Public Transport", "Transport department"),
    NOISE_POLLUTION("Noise Pollution", "Police department"),
    AIR_POLLUTION("Air Pollution", "Pollution control board"),
    ANIMAL_MENACE("Stray Animal Menace", "Animal control"),
    ILLEGAL_CONSTRUCTION("Illegal Construction", "Municipal corporation"),
    OTHER("Other Issues", "General administration");

    private final String displayName;
    private final String responsibleDepartment;

    IssueCategory(String displayName, String responsibleDepartment) {
        this.displayName = displayName;
        this.responsibleDepartment = responsibleDepartment;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getResponsibleDepartment() {
        return responsibleDepartment;
    }
}