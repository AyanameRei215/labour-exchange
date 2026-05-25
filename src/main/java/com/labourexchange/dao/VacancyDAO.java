package com.labourexchange.dao;

import com.labourexchange.model.Application;
import com.labourexchange.model.Vacancy;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO для роботи з вакансіями та заявками.
 * Принцип Dependency Inversion: отримує Connection ззовні (IoC).
 */
public class VacancyDAO {

    private final Connection conn;

    /** Продакшн-конструктор. */
    public VacancyDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /** Тестовий конструктор: приймає довільне з'єднання (in-memory). */
    public VacancyDAO(Connection conn) {
        this.conn = conn;
    }

    // ─── CRUD для Vacancies ───────────────────────────────────────────────────

    public int insert(Vacancy v) throws SQLException {
        String sql = "INSERT INTO Vacancies (job_title, salary, employer_name, requirements) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getJobTitle());
            ps.setInt(2, v.getSalary());
            ps.setString(3, v.getEmployerName());
            ps.setString(4, v.getRequirements());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int id = keys.next() ? keys.getInt(1) : -1;
            v.setId(id);
            return id;
        }
    }

    public void update(Vacancy v) throws SQLException {
        String sql = "UPDATE Vacancies SET job_title=?, salary=?, employer_name=?, requirements=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getJobTitle());
            ps.setInt(2, v.getSalary());
            ps.setString(3, v.getEmployerName());
            ps.setString(4, v.getRequirements());
            ps.setInt(5, v.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Vacancies WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Vacancy> findAll() throws SQLException {
        List<Vacancy> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Vacancies ORDER BY job_title")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Vacancy findById(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM Vacancies WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public List<Vacancy> searchByTitle(String query) throws SQLException {
        List<Vacancy> list = new ArrayList<>();
        // LOWER() у SQLite не працює з кирилицею — використовуємо LIKE напряму
        String sql = "SELECT * FROM Vacancies WHERE job_title LIKE ? ORDER BY job_title";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + query + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Vacancy> searchBySalaryMin(int minSalary) throws SQLException {
        List<Vacancy> list = new ArrayList<>();
        String sql = "SELECT * FROM Vacancies WHERE salary >= ? ORDER BY salary DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, minSalary);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ─── Applications (заявки) ────────────────────────────────────────────────

    public int insertApplication(Application a) throws SQLException {
        String sql = "INSERT INTO Applications (unemployed_id, vacancy_id, interview_date, result) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getUnemployedId());
            ps.setInt(2, a.getVacancyId());
            ps.setString(3, a.getInterviewDate() != null ? a.getInterviewDate().toString() : null);
            ps.setString(4, a.getResult());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int id = keys.next() ? keys.getInt(1) : -1;
            a.setId(id);
            return id;
        }
    }

    public void updateApplicationResult(int applicationId, String result) throws SQLException {
        String sql = "UPDATE Applications SET result=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, result);
            ps.setInt(2, applicationId);
            ps.executeUpdate();
        }
    }

    public void deleteApplication(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Applications WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Application> findAllApplications() throws SQLException {
        List<Application> list = new ArrayList<>();
        String sql = """
            SELECT a.*, u.full_name, v.job_title
            FROM Applications a
            JOIN Unemployed u ON a.unemployed_id = u.id
            JOIN Vacancies  v ON a.vacancy_id    = v.id
            ORDER BY a.interview_date DESC
        """;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Application app = mapApplication(rs);
                app.setUnemployedName(rs.getString("full_name"));
                app.setVacancyTitle(rs.getString("job_title"));
                list.add(app);
            }
        }
        return list;
    }

    public List<Application> findApplicationsByUnemployed(int unemployedId) throws SQLException {
        List<Application> list = new ArrayList<>();
        String sql = """
            SELECT a.*, u.full_name, v.job_title
            FROM Applications a
            JOIN Unemployed u ON a.unemployed_id = u.id
            JOIN Vacancies  v ON a.vacancy_id    = v.id
            WHERE a.unemployed_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, unemployedId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Application app = mapApplication(rs);
                app.setUnemployedName(rs.getString("full_name"));
                app.setVacancyTitle(rs.getString("job_title"));
                list.add(app);
            }
        }
        return list;
    }

    // ─── Маппінг ─────────────────────────────────────────────────────────────

    private Vacancy mapRow(ResultSet rs) throws SQLException {
        Vacancy v = new Vacancy();
        v.setId(rs.getInt("id"));
        v.setJobTitle(rs.getString("job_title"));
        v.setSalary(rs.getInt("salary"));
        v.setEmployerName(rs.getString("employer_name"));
        v.setRequirements(rs.getString("requirements"));
        return v;
    }

    private Application mapApplication(ResultSet rs) throws SQLException {
        Application a = new Application();
        a.setId(rs.getInt("id"));
        a.setUnemployedId(rs.getInt("unemployed_id"));
        a.setVacancyId(rs.getInt("vacancy_id"));
        String d = rs.getString("interview_date");
        if (d != null && !d.isEmpty()) a.setInterviewDate(LocalDate.parse(d));
        a.setResult(rs.getString("result"));
        return a;
    }
}
