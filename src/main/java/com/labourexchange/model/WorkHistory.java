package com.labourexchange.model;

/**
 * Модель досвіду роботи безробітного (зв'язок 1:N з Unemployed).
 */
public class WorkHistory {

    private int id;
    private int unemployedId;
    private String companyName;
    private String position;
    private int yearsWorked;

    public WorkHistory() {}

    public WorkHistory(int unemployedId, String companyName, String position, int yearsWorked) {
        this.unemployedId = unemployedId;
        this.companyName = companyName;
        this.position = position;
        this.yearsWorked = yearsWorked;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUnemployedId() { return unemployedId; }
    public void setUnemployedId(int unemployedId) { this.unemployedId = unemployedId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public int getYearsWorked() { return yearsWorked; }
    public void setYearsWorked(int yearsWorked) { this.yearsWorked = yearsWorked; }

    @Override
    public String toString() {
        return position + " у " + companyName + " (" + yearsWorked + " р.)";
    }
}
