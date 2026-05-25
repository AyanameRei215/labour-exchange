package com.labourexchange.controller;

import com.labourexchange.dao.UnemployedDAO;
import com.labourexchange.model.Education;
import com.labourexchange.model.Unemployed;
import com.labourexchange.model.WorkHistory;

import java.sql.SQLException;
import java.util.List;

/**
 * Контролер для операцій з безробітними.
 * Відповідає за бізнес-логіку та валідацію перед зверненням до DAO.
 * Принцип Dependency Inversion: залежить від абстракцій (DAO), а не від реалізацій.
 */
public class UnemployedController {

    private final UnemployedDAO dao;

    // Ін'єкція залежності через конструктор (Inversion of Control)
    public UnemployedController(UnemployedDAO dao) {
        this.dao = dao;
    }

    /**
     * Зберегти нового безробітного після валідації.
     */
    public Unemployed save(Unemployed u) throws SQLException, IllegalArgumentException {
        validate(u);
        dao.insert(u);
        return u;
    }

    /**
     * Оновити існуючого безробітного.
     */
    public void update(Unemployed u) throws SQLException, IllegalArgumentException {
        validate(u);
        dao.update(u);
    }

    /**
     * Видалити безробітного за id.
     */
    public void delete(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Невірний id: " + id);
        dao.delete(id);
    }

    /**
     * Отримати всіх безробітних з їхньою освітою та досвідом.
     */
    public List<Unemployed> getAll() throws SQLException {
        List<Unemployed> list = dao.findAll();
        for (Unemployed u : list) {
            u.setEducationList(dao.findEducationByUnemployedId(u.getId()));
            u.setWorkHistoryList(dao.findWorkHistoryByUnemployedId(u.getId()));
        }
        return list;
    }

    /**
     * Отримати безробітного з усіма деталями.
     */
    public Unemployed getById(int id) throws SQLException {
        Unemployed u = dao.findById(id);
        if (u != null) {
            u.setEducationList(dao.findEducationByUnemployedId(id));
            u.setWorkHistoryList(dao.findWorkHistoryByUnemployedId(id));
        }
        return u;
    }

    /**
     * Пошук за ім'ям.
     */
    public List<Unemployed> searchByName(String query) throws SQLException {
        if (query == null || query.isBlank()) return getAll();
        return dao.searchByName(query.trim());
    }

    /**
     * Пошук за статусом.
     */
    public List<Unemployed> searchByStatus(String status) throws SQLException {
        if (status == null || status.isBlank() || status.equals("всі")) return getAll();
        return dao.searchByStatus(status);
    }

    // ─── Операції з освітою ───────────────────────────────────────────────────

    public void addEducation(Education e) throws SQLException {
        if (e.getInstitution() == null || e.getInstitution().isBlank())
            throw new IllegalArgumentException("Назва закладу не може бути порожньою");
        dao.insertEducation(e);
    }

    public void deleteEducation(int educationId) throws SQLException {
        dao.deleteEducation(educationId);
    }

    // ─── Операції з досвідом роботи ───────────────────────────────────────────

    public void addWorkHistory(WorkHistory wh) throws SQLException {
        if (wh.getCompanyName() == null || wh.getCompanyName().isBlank())
            throw new IllegalArgumentException("Назва компанії не може бути порожньою");
        dao.insertWorkHistory(wh);
    }

    public void deleteWorkHistory(int workHistoryId) throws SQLException {
        dao.deleteWorkHistory(workHistoryId);
    }

    // ─── Валідація ────────────────────────────────────────────────────────────

    private void validate(Unemployed u) {
        if (u.getFullName() == null || u.getFullName().isBlank())
            throw new IllegalArgumentException("ПІБ є обов'язковим полем");
        if (u.getFullName().length() < 5)
            throw new IllegalArgumentException("ПІБ занадто коротке (мінімум 5 символів)");
        if (u.getPhone() != null && !u.getPhone().isBlank() &&
                !u.getPhone().matches("^[\\+]?[0-9\\s\\-\\(\\)]{7,15}$"))
            throw new IllegalArgumentException("Невірний формат телефону");
    }
}
