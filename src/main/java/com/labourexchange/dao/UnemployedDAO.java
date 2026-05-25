package com.labourexchange.dao;

import com.labourexchange.model.Education;
import com.labourexchange.model.Unemployed;
import com.labourexchange.model.WorkHistory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO для роботи з безробітними.
 * Реалізує патерн DAO (Data Access Object) — ізолює SQL від бізнес-логіки.
 * Принцип Open/Closed: легко розширити новими методами пошуку.
 * Принцип Dependency Inversion: отримує Connection ззовні (IoC).
 */
public class UnemployedDAO {

    private final Connection conn;

    /** Продакшн-конструктор: підключається до синглтон-БД. */
    public UnemployedDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /** Тестовий конструктор: приймає довільне з'єднання (in-memory). */
    public UnemployedDAO(Connection conn) {
        this.conn = conn;
    }

    // ─── CRUD для Unemployed ──────────────────────────────────────────────────

    public int insert(Unemployed u) throws SQLException {
        String sql = "INSERT INTO Unemployed (full_name, birth_date, phone, address, status) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getBirthDate() != null ? u.getBirthDate().toString() : null);
            ps.setString(3, u.getPhone());
            ps.setString(4, u.getAddress());
            ps.setString(5, u.getStatus());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int id = keys.next() ? keys.getInt(1) : -1;
            u.setId(id);
            return id;
        }
    }

    public void update(Unemployed u) throws SQLException {
        String sql = "UPDATE Unemployed SET full_name=?, birth_date=?, phone=?, address=?, status=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getBirthDate() != null ? u.getBirthDate().toString() : null);
            ps.setString(3, u.getPhone());
            ps.setString(4, u.getAddress());
            ps.setString(5, u.getStatus());
            ps.setInt(6, u.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Unemployed WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Unemployed> findAll() throws SQLException {
        List<Unemployed> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Unemployed ORDER BY full_name")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Unemployed findById(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM Unemployed WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public List<Unemployed> searchByName(String query) throws SQLException {
        List<Unemployed> list = new ArrayList<>();
        // LOWER() у SQLite не працює з кирилицею, тому шукаємо без зміни регістру:
        // передаємо оригінальний рядок і використовуємо LIKE без LOWER.
        // Для регістронезалежного пошуку латиниці SQLite LIKE вже нечутливий до регістру.
        String sql = "SELECT * FROM Unemployed WHERE full_name LIKE ? ORDER BY full_name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + query + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Unemployed> searchByStatus(String status) throws SQLException {
        List<Unemployed> list = new ArrayList<>();
        String sql = "SELECT * FROM Unemployed WHERE status=? ORDER BY full_name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ─── Освіта (Education) ───────────────────────────────────────────────────

    public void insertEducation(Education e) throws SQLException {
        String sql = "INSERT INTO Education (unemployed_id, institution, degree, graduation_year) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getUnemployedId());
            ps.setString(2, e.getInstitution());
            ps.setString(3, e.getDegree());
            ps.setInt(4, e.getGraduationYear());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) e.setId(keys.getInt(1));
        }
    }

    public List<Education> findEducationByUnemployedId(int unemployedId) throws SQLException {
        List<Education> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM Education WHERE unemployed_id=?")) {
            ps.setInt(1, unemployedId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Education ed = new Education();
                ed.setId(rs.getInt("id"));
                ed.setUnemployedId(rs.getInt("unemployed_id"));
                ed.setInstitution(rs.getString("institution"));
                ed.setDegree(rs.getString("degree"));
                ed.setGraduationYear(rs.getInt("graduation_year"));
                list.add(ed);
            }
        }
        return list;
    }

    public void deleteEducation(int educationId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Education WHERE id=?")) {
            ps.setInt(1, educationId);
            ps.executeUpdate();
        }
    }

    // ─── Досвід роботи (WorkHistory) ─────────────────────────────────────────

    public void insertWorkHistory(WorkHistory wh) throws SQLException {
        String sql = "INSERT INTO Work_History (unemployed_id, company_name, position, years_worked) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, wh.getUnemployedId());
            ps.setString(2, wh.getCompanyName());
            ps.setString(3, wh.getPosition());
            ps.setInt(4, wh.getYearsWorked());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) wh.setId(keys.getInt(1));
        }
    }

    public List<WorkHistory> findWorkHistoryByUnemployedId(int unemployedId) throws SQLException {
        List<WorkHistory> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM Work_History WHERE unemployed_id=?")) {
            ps.setInt(1, unemployedId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                WorkHistory wh = new WorkHistory();
                wh.setId(rs.getInt("id"));
                wh.setUnemployedId(rs.getInt("unemployed_id"));
                wh.setCompanyName(rs.getString("company_name"));
                wh.setPosition(rs.getString("position"));
                wh.setYearsWorked(rs.getInt("years_worked"));
                list.add(wh);
            }
        }
        return list;
    }

    public void deleteWorkHistory(int workHistoryId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Work_History WHERE id=?")) {
            ps.setInt(1, workHistoryId);
            ps.executeUpdate();
        }
    }

    // ─── Допоміжні методи ────────────────────────────────────────────────────

    private Unemployed mapRow(ResultSet rs) throws SQLException {
        Unemployed u = new Unemployed();
        u.setId(rs.getInt("id"));
        u.setFullName(rs.getString("full_name"));
        String bd = rs.getString("birth_date");
        if (bd != null && !bd.isEmpty()) u.setBirthDate(LocalDate.parse(bd));
        u.setPhone(rs.getString("phone"));
        u.setAddress(rs.getString("address"));
        u.setStatus(rs.getString("status"));
        return u;
    }
}
