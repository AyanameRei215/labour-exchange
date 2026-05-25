package com.labourexchange.model;

import java.time.LocalDate;

/**
 * Модель заявки на вакансію (зв'язок M:N між Unemployed та Vacancy).
 */
public class Application {

    private int id;
    private int unemployedId;
    private int vacancyId;
    private LocalDate interviewDate;
    private String result; // "очікує", "прийнято", "відмовлено"

    // Денормалізовані поля для зручності відображення в UI
    private String unemployedName;
    private String vacancyTitle;

    public Application() {}

    public Application(int unemployedId, int vacancyId, LocalDate interviewDate, String result) {
        this.unemployedId = unemployedId;
        this.vacancyId = vacancyId;
        this.interviewDate = interviewDate;
        this.result = result;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUnemployedId() { return unemployedId; }
    public void setUnemployedId(int unemployedId) { this.unemployedId = unemployedId; }

    public int getVacancyId() { return vacancyId; }
    public void setVacancyId(int vacancyId) { this.vacancyId = vacancyId; }

    public LocalDate getInterviewDate() { return interviewDate; }
    public void setInterviewDate(LocalDate interviewDate) { this.interviewDate = interviewDate; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public String getUnemployedName() { return unemployedName; }
    public void setUnemployedName(String unemployedName) { this.unemployedName = unemployedName; }

    public String getVacancyTitle() { return vacancyTitle; }
    public void setVacancyTitle(String vacancyTitle) { this.vacancyTitle = vacancyTitle; }
}
