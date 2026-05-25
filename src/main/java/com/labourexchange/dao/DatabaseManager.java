package com.labourexchange.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Менеджер бази даних — реалізує патерн Singleton.
 * Відповідає за підключення до SQLite та ініціалізацію схеми БД.
 * Принцип Single Responsibility: лише управління з'єднанням і схемою.
 *
 * Підтримує два режими:
 *  - файловий (продакшн): jdbc:sqlite:labour_exchange.db
 *  - in-memory  (тести):  jdbc:sqlite::memory:
 */
public class DatabaseManager {

    private static final String DEFAULT_URL = "jdbc:sqlite:labour_exchange.db";

    // volatile гарантує видимість між потоками (double-checked locking)
    private static volatile DatabaseManager instance;

    private final Connection connection;

    private DatabaseManager(String url) {
        try {
            connection = DriverManager.getConnection(url);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            initSchema();
        } catch (SQLException e) {
            throw new RuntimeException("Помилка підключення до бази даних: " + e.getMessage(), e);
        }
    }

    /**
     * Отримати продакшн-екземпляр (файлова БД).
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager(DEFAULT_URL);
                }
            }
        }
        return instance;
    }

    /**
     * Створити окремий ізольований екземпляр для тестів (in-memory SQLite).
     * Не зберігається у статичному полі — кожен тест-клас отримує свою БД.
     */
    public static DatabaseManager createInMemory() {
        return new DatabaseManager("jdbc:sqlite::memory:");
    }

    /**
     * Скинути синглтон (використовується лише в тестах, що тестують сам синглтон).
     */
    static synchronized void resetInstance() {
        if (instance != null) {
            instance.close();
            instance = null;
        }
    }

    public Connection getConnection() {
        return connection;
    }

    /**
     * Ініціалізація схеми БД при першому запуску.
     * CREATE TABLE IF NOT EXISTS — безпечно запускати кожного разу.
     */
    private void initSchema() throws SQLException {
        Statement stmt = connection.createStatement();

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS Unemployed (
                id        INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name VARCHAR(255) NOT NULL,
                birth_date DATE,
                phone     VARCHAR(20),
                address   VARCHAR(255),
                status    VARCHAR(50) DEFAULT 'активний'
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS Vacancies (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                job_title     VARCHAR(255) NOT NULL,
                salary        INTEGER DEFAULT 0,
                employer_name VARCHAR(255),
                requirements  TEXT
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS Education (
                id              INTEGER PRIMARY KEY AUTOINCREMENT,
                unemployed_id   INTEGER NOT NULL,
                institution     VARCHAR(255),
                degree          VARCHAR(100),
                graduation_year INTEGER,
                FOREIGN KEY (unemployed_id) REFERENCES Unemployed(id) ON DELETE CASCADE
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS Work_History (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                unemployed_id INTEGER NOT NULL,
                company_name  VARCHAR(255),
                position      VARCHAR(255),
                years_worked  INTEGER DEFAULT 0,
                FOREIGN KEY (unemployed_id) REFERENCES Unemployed(id) ON DELETE CASCADE
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS Applications (
                id             INTEGER PRIMARY KEY AUTOINCREMENT,
                unemployed_id  INTEGER NOT NULL,
                vacancy_id     INTEGER NOT NULL,
                interview_date DATE,
                result         VARCHAR(50) DEFAULT 'очікує',
                FOREIGN KEY (unemployed_id) REFERENCES Unemployed(id) ON DELETE CASCADE,
                FOREIGN KEY (vacancy_id)    REFERENCES Vacancies(id)  ON DELETE CASCADE
            )
        """);

        stmt.close();
    }

    /**
     * Закрити з'єднання (викликати при завершенні програми).
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Помилка закриття з'єднання: " + e.getMessage());
        }
    }
}
