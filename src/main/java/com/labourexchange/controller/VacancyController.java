package com.labourexchange.controller;

import com.labourexchange.dao.VacancyDAO;
import com.labourexchange.model.Application;
import com.labourexchange.model.Vacancy;

import java.sql.SQLException;
import java.util.List;

/**
 * Контролер для операцій з вакансіями та заявками.
 */
public class VacancyController {

    private final VacancyDAO dao;

    public VacancyController(VacancyDAO dao) {
        this.dao = dao;
    }

    public Vacancy save(Vacancy v) throws SQLException {
        validate(v);
        dao.insert(v);
        return v;
    }

    public void update(Vacancy v) throws SQLException {
        validate(v);
        dao.update(v);
    }

    public void delete(int id) throws SQLException {
        dao.delete(id);
    }

    public List<Vacancy> getAll() throws SQLException {
        return dao.findAll();
    }

    public List<Vacancy> searchByTitle(String query) throws SQLException {
        if (query == null || query.isBlank()) return getAll();
        return dao.searchByTitle(query.trim());
    }

    public List<Vacancy> searchBySalaryMin(int minSalary) throws SQLException {
        return dao.searchBySalaryMin(minSalary);
    }

    // ─── Заявки ───────────────────────────────────────────────────────────────

    public Application createApplication(Application a) throws SQLException {
        dao.insertApplication(a);
        return a;
    }

    public void updateApplicationResult(int appId, String result) throws SQLException {
        List<String> allowed = List.of("очікує", "прийнято", "відмовлено");
        if (!allowed.contains(result))
            throw new IllegalArgumentException("Невірний результат: " + result);
        dao.updateApplicationResult(appId, result);
    }

    public void deleteApplication(int id) throws SQLException {
        dao.deleteApplication(id);
    }

    public List<Application> getAllApplications() throws SQLException {
        return dao.findAllApplications();
    }

    public List<Application> getApplicationsByUnemployed(int unemployedId) throws SQLException {
        return dao.findApplicationsByUnemployed(unemployedId);
    }

    // ─── Валідація ────────────────────────────────────────────────────────────

    private void validate(Vacancy v) {
        if (v.getJobTitle() == null || v.getJobTitle().isBlank())
            throw new IllegalArgumentException("Назва посади є обов'язковим полем");
        if (v.getSalary() < 0)
            throw new IllegalArgumentException("Зарплата не може бути від'ємною");
    }
}
