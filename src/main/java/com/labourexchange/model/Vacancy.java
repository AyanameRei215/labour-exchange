package com.labourexchange.model;

/**
 * Модель вакансії.
 */
public class Vacancy {

    private int id;
    private String jobTitle;
    private int salary;
    private String employerName;
    private String requirements;

    public Vacancy() {}

    public Vacancy(String jobTitle, int salary, String employerName, String requirements) {
        this.jobTitle = jobTitle;
        this.salary = salary;
        this.employerName = employerName;
        this.requirements = requirements;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public int getSalary() { return salary; }
    public void setSalary(int salary) { this.salary = salary; }

    public String getEmployerName() { return employerName; }
    public void setEmployerName(String employerName) { this.employerName = employerName; }

    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }

    @Override
    public String toString() {
        return jobTitle + " — " + employerName + " (" + salary + " грн)";
    }
}
