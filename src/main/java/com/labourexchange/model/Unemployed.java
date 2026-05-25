package com.labourexchange.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Модель безробітного — центральна сутність системи.
 * Дотримується принципу Single Responsibility (SRP).
 */
public class Unemployed {

    private int id;
    private String fullName;
    private LocalDate birthDate;
    private String phone;
    private String address;
    private String status; // "активний", "працевлаштований", "на співбесіді"

    // Зв'язані дані (Composition over Inheritance)
    private List<Education> educationList = new ArrayList<>();
    private List<WorkHistory> workHistoryList = new ArrayList<>();

    public Unemployed() {}

    public Unemployed(String fullName, LocalDate birthDate, String phone,
                      String address, String status) {
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.phone = phone;
        this.address = address;
        this.status = status;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<Education> getEducationList() { return educationList; }
    public void setEducationList(List<Education> educationList) { this.educationList = educationList; }

    public List<WorkHistory> getWorkHistoryList() { return workHistoryList; }
    public void setWorkHistoryList(List<WorkHistory> workHistoryList) { this.workHistoryList = workHistoryList; }

    @Override
    public String toString() {
        return fullName + " [" + status + "]";
    }
}
