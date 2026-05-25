package com.labourexchange.model;

/**
 * Модель освіти безробітного (зв'язок 1:N з Unemployed).
 */
public class Education {

    private int id;
    private int unemployedId;
    private String institution;
    private String degree;
    private int graduationYear;

    public Education() {}

    public Education(int unemployedId, String institution, String degree, int graduationYear) {
        this.unemployedId = unemployedId;
        this.institution = institution;
        this.degree = degree;
        this.graduationYear = graduationYear;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUnemployedId() { return unemployedId; }
    public void setUnemployedId(int unemployedId) { this.unemployedId = unemployedId; }

    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }

    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }

    public int getGraduationYear() { return graduationYear; }
    public void setGraduationYear(int graduationYear) { this.graduationYear = graduationYear; }

    @Override
    public String toString() {
        return degree + ", " + institution + " (" + graduationYear + ")";
    }
}
