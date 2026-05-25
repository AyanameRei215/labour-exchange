package com.labourexchange;

import com.labourexchange.controller.UnemployedController;
import com.labourexchange.controller.VacancyController;
import com.labourexchange.dao.DatabaseManager;
import com.labourexchange.dao.UnemployedDAO;
import com.labourexchange.dao.VacancyDAO;
import com.labourexchange.model.*;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести бізнес-логіки (JUnit 5).
 *
 * Кожен тестовий клас отримує власну ізольовану in-memory SQLite базу даних
 * через DatabaseManager.createInMemory(). Це гарантує:
 *  - повну ізоляцію між запусками (жодного залишкового файлу на диску);
 *  - детермінований стан: кожен тест починається з чистої БД;
 *  - швидкість: in-memory операції значно швидші за файлові.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LabourExchangeTest {

    // Одна in-memory БД на весь тест-клас — ізольована від продакшн-файлу
    private static DatabaseManager db;
    private static Connection      conn;

    private static UnemployedController unemployedCtrl;
    private static VacancyController    vacancyCtrl;

    @BeforeAll
    static void setup() {
        db   = DatabaseManager.createInMemory();
        conn = db.getConnection();
        unemployedCtrl = new UnemployedController(new UnemployedDAO(conn));
        vacancyCtrl    = new VacancyController(new VacancyDAO(conn));
    }

    @AfterAll
    static void teardown() {
        db.close();
    }

    // =========================================================================
    // Тести: Unemployed — базові CRUD операції
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("Збереження безробітного з коректними даними")
    void testSaveUnemployed_valid() throws SQLException {
        Unemployed u = new Unemployed("Шевченко Тарас Григорович",
                LocalDate.of(1990, 3, 9), "+380501234567", "Київ", "активний");
        unemployedCtrl.save(u);
        assertTrue(u.getId() > 0, "ID має бути присвоєно після збереження");
    }

    @Test
    @Order(2)
    @DisplayName("Збереження без ПІБ кидає виняток")
    void testSaveUnemployed_emptyName() {
        Unemployed u = new Unemployed("", LocalDate.now(), "+380500000000", "", "активний");
        assertThrows(IllegalArgumentException.class, () -> unemployedCtrl.save(u),
                "Порожнє ПІБ повинно кидати IllegalArgumentException");
    }

    @Test
    @Order(3)
    @DisplayName("Занадто коротке ПІБ кидає виняток")
    void testSaveUnemployed_shortName() {
        Unemployed u = new Unemployed("Іва", null, null, null, "активний");
        assertThrows(IllegalArgumentException.class, () -> unemployedCtrl.save(u));
    }

    @Test
    @Order(4)
    @DisplayName("Невірний формат телефону кидає виняток")
    void testSaveUnemployed_invalidPhone() {
        Unemployed u = new Unemployed("Коваленко Іван Петрович", null, "not-a-phone", null, "активний");
        assertThrows(IllegalArgumentException.class, () -> unemployedCtrl.save(u));
    }

    @Test
    @Order(5)
    @DisplayName("Пошук за ім'ям повертає коректні результати")
    void testSearchByName() throws SQLException {
        Unemployed u = new Unemployed("Франко Іван Якович",
                LocalDate.of(1985, 8, 27), "+380661112233", "Львів", "активний");
        unemployedCtrl.save(u);

        List<Unemployed> results = unemployedCtrl.searchByName("Франко");
        assertFalse(results.isEmpty(), "Пошук 'Франко' повинен знайти запис");
        assertTrue(results.stream().anyMatch(r -> r.getFullName().contains("Франко")));
    }

    @Test
    @Order(6)
    @DisplayName("Пошук з пустим рядком повертає всіх")
    void testSearchByName_empty() throws SQLException {
        List<Unemployed> all   = unemployedCtrl.getAll();
        List<Unemployed> found = unemployedCtrl.searchByName("");
        assertEquals(all.size(), found.size(), "Пустий запит повинен повертати всіх");
    }

    @Test
    @Order(7)
    @DisplayName("Оновлення статусу безробітного")
    void testUpdateUnemployed() throws SQLException {
        Unemployed u = new Unemployed("Леся Українка Тест",
                null, null, null, "активний");
        unemployedCtrl.save(u);
        u.setStatus("працевлаштований");
        assertDoesNotThrow(() -> unemployedCtrl.update(u));

        Unemployed updated = unemployedCtrl.getById(u.getId());
        assertNotNull(updated);
        assertEquals("працевлаштований", updated.getStatus());
    }

    @Test
    @Order(8)
    @DisplayName("Видалення безробітного")
    void testDeleteUnemployed() throws SQLException {
        Unemployed u = new Unemployed("Петренко Видалення Тест",
                null, null, null, "активний");
        unemployedCtrl.save(u);
        int id = u.getId();

        unemployedCtrl.delete(id);
        assertNull(unemployedCtrl.getById(id), "Після видалення запис не повинен знаходитись");
    }

    @Test
    @Order(9)
    @DisplayName("Видалення з невірним id кидає виняток")
    void testDeleteUnemployed_invalidId() {
        assertThrows(IllegalArgumentException.class, () -> unemployedCtrl.delete(-1));
    }

    @Test
    @Order(10)
    @DisplayName("Пошук за статусом повертає лише відповідні записи")
    void testSearchByStatus() throws SQLException {
        Unemployed u = new Unemployed("Борець Статус Тест",
                null, null, null, "на співбесіді");
        unemployedCtrl.save(u);

        List<Unemployed> results = unemployedCtrl.searchByStatus("на співбесіді");
        assertFalse(results.isEmpty());
        assertTrue(results.stream().allMatch(r -> r.getStatus().equals("на співбесіді")),
                "Всі результати повинні мати статус 'на співбесіді'");
    }

    // =========================================================================
    // Тести: Education — освіта безробітного
    // =========================================================================

    @Test
    @Order(11)
    @DisplayName("Додавання освіти до безробітного")
    void testAddEducation() throws SQLException {
        Unemployed u = new Unemployed("Студент Освіта Тест", null, null, null, "активний");
        unemployedCtrl.save(u);

        Education ed = new Education();
        ed.setUnemployedId(u.getId());
        ed.setInstitution("КПІ ім. Ігоря Сікорського");
        ed.setDegree("бакалавр");
        ed.setGraduationYear(2024);
        assertDoesNotThrow(() -> unemployedCtrl.addEducation(ed));

        Unemployed loaded = unemployedCtrl.getById(u.getId());
        assertNotNull(loaded);
        assertFalse(loaded.getEducationList().isEmpty(), "Список освіти не повинен бути порожнім");
        assertEquals("КПІ ім. Ігоря Сікорського", loaded.getEducationList().get(0).getInstitution());
    }

    @Test
    @Order(12)
    @DisplayName("Освіта без назви закладу кидає виняток")
    void testAddEducation_emptyInstitution() throws SQLException {
        Unemployed u = new Unemployed("Студент Валідація Тест", null, null, null, "активний");
        unemployedCtrl.save(u);

        Education ed = new Education();
        ed.setUnemployedId(u.getId());
        ed.setInstitution("");
        assertThrows(IllegalArgumentException.class, () -> unemployedCtrl.addEducation(ed));
    }

    @Test
    @Order(13)
    @DisplayName("Видалення освіти безробітного")
    void testDeleteEducation() throws SQLException {
        Unemployed u = new Unemployed("Студент Видалення Освіта", null, null, null, "активний");
        unemployedCtrl.save(u);

        Education ed = new Education();
        ed.setUnemployedId(u.getId());
        ed.setInstitution("Тестовий університет");
        ed.setDegree("магістр");
        ed.setGraduationYear(2025);
        unemployedCtrl.addEducation(ed);

        assertTrue(ed.getId() > 0, "ID освіти повинен бути присвоєний");
        assertDoesNotThrow(() -> unemployedCtrl.deleteEducation(ed.getId()));

        Unemployed loaded = unemployedCtrl.getById(u.getId());
        assertTrue(loaded.getEducationList().isEmpty(), "Список освіти повинен бути порожній після видалення");
    }

    // =========================================================================
    // Тести: Vacancy — вакансії
    // =========================================================================

    @Test
    @Order(14)
    @DisplayName("Збереження вакансії з коректними даними")
    void testSaveVacancy_valid() throws SQLException {
        Vacancy v = new Vacancy("Java Developer", 50000, "ТОВ Тест", "Java, Spring");
        vacancyCtrl.save(v);
        assertTrue(v.getId() > 0, "ID вакансії має бути присвоєно");
    }

    @Test
    @Order(15)
    @DisplayName("Вакансія без назви кидає виняток")
    void testSaveVacancy_emptyTitle() {
        Vacancy v = new Vacancy("", 30000, "Компанія", "");
        assertThrows(IllegalArgumentException.class, () -> vacancyCtrl.save(v));
    }

    @Test
    @Order(16)
    @DisplayName("Вакансія з від'ємною зарплатою кидає виняток")
    void testSaveVacancy_negativeSalary() {
        Vacancy v = new Vacancy("QA Engineer", -1000, "Компанія", "");
        assertThrows(IllegalArgumentException.class, () -> vacancyCtrl.save(v));
    }

    @Test
    @Order(17)
    @DisplayName("Пошук вакансій за назвою посади")
    void testSearchVacancyByTitle() throws SQLException {
        vacancyCtrl.save(new Vacancy("Python Developer", 45000, "IT Corp", "Python, Django"));

        List<Vacancy> results = vacancyCtrl.searchByTitle("Python");
        assertFalse(results.isEmpty());
        assertTrue(results.stream().anyMatch(v -> v.getJobTitle().contains("Python")));
    }

    @Test
    @Order(18)
    @DisplayName("Пошук вакансій за мінімальною зарплатою")
    void testSearchVacancyBySalary() throws SQLException {
        List<Vacancy> results = vacancyCtrl.searchBySalaryMin(40000);
        assertTrue(results.stream().allMatch(v -> v.getSalary() >= 40000),
                "Всі результати повинні мати зарплату >= 40000");
    }

    @Test
    @Order(19)
    @DisplayName("Видалення вакансії")
    void testDeleteVacancy() throws SQLException {
        Vacancy v = new Vacancy("Тест Видалення", 10000, "Фірма", "");
        vacancyCtrl.save(v);
        int id = v.getId();

        vacancyCtrl.delete(id);
        List<Vacancy> all = vacancyCtrl.getAll();
        assertTrue(all.stream().noneMatch(x -> x.getId() == id));
    }

    // =========================================================================
    // Тести: Application — заявки на вакансії (M:N)
    // =========================================================================

    @Test
    @Order(20)
    @DisplayName("Створення заявки на вакансію")
    void testCreateApplication() throws SQLException {
        Unemployed u = new Unemployed("Заявник Тест Перший", null, null, null, "активний");
        unemployedCtrl.save(u);
        Vacancy v = new Vacancy("Frontend Developer", 42000, "WebStudio", "React, TypeScript");
        vacancyCtrl.save(v);

        Application app = new Application(u.getId(), v.getId(),
                LocalDate.of(2026, 6, 15), "очікує");
        assertDoesNotThrow(() -> vacancyCtrl.createApplication(app));
        assertTrue(app.getId() > 0, "ID заявки має бути присвоєно після збереження");
    }

    @Test
    @Order(21)
    @DisplayName("Отримання всіх заявок повертає непорожній список")
    void testGetAllApplications() throws SQLException {
        List<Application> apps = vacancyCtrl.getAllApplications();
        assertFalse(apps.isEmpty(), "Після створення заявки список не повинен бути порожнім");
    }

    @Test
    @Order(22)
    @DisplayName("Отримання заявок конкретного безробітного")
    void testGetApplicationsByUnemployed() throws SQLException {
        Unemployed u = new Unemployed("Заявник Конкретний Тест", null, null, null, "активний");
        unemployedCtrl.save(u);
        Vacancy v = new Vacancy("DevOps Engineer", 60000, "CloudCo", "Kubernetes, Docker");
        vacancyCtrl.save(v);

        Application app = new Application(u.getId(), v.getId(), LocalDate.now(), "очікує");
        vacancyCtrl.createApplication(app);

        List<Application> apps = vacancyCtrl.getApplicationsByUnemployed(u.getId());
        assertFalse(apps.isEmpty(), "Список заявок безробітного не повинен бути порожнім");
        assertTrue(apps.stream().allMatch(a -> a.getUnemployedId() == u.getId()),
                "Всі заявки повинні належати цьому безробітному");
    }

    @Test
    @Order(23)
    @DisplayName("Оновлення результату заявки на 'прийнято'")
    void testUpdateApplicationResult_accepted() throws SQLException {
        Unemployed u = new Unemployed("Успішний Кандидат Тест", null, null, null, "активний");
        unemployedCtrl.save(u);
        Vacancy v = new Vacancy("Data Analyst", 38000, "DataCorp", "SQL, Python");
        vacancyCtrl.save(v);

        Application app = new Application(u.getId(), v.getId(), LocalDate.now(), "очікує");
        vacancyCtrl.createApplication(app);

        assertDoesNotThrow(() -> vacancyCtrl.updateApplicationResult(app.getId(), "прийнято"));

        // Перевіряємо, що результат змінився
        List<Application> apps = vacancyCtrl.getApplicationsByUnemployed(u.getId());
        Application updated = apps.stream()
                .filter(a -> a.getId() == app.getId())
                .findFirst()
                .orElse(null);
        assertNotNull(updated);
        assertEquals("прийнято", updated.getResult());
    }

    @Test
    @Order(24)
    @DisplayName("Оновлення результату на невірне значення кидає виняток")
    void testUpdateApplicationResult_invalid() throws SQLException {
        Unemployed u = new Unemployed("Невірний Результат Тест", null, null, null, "активний");
        unemployedCtrl.save(u);
        Vacancy v = new Vacancy("Tester QA", 30000, "TestFirm", "Selenium");
        vacancyCtrl.save(v);

        Application app = new Application(u.getId(), v.getId(), null, "очікує");
        vacancyCtrl.createApplication(app);

        assertThrows(IllegalArgumentException.class,
                () -> vacancyCtrl.updateApplicationResult(app.getId(), "невідомо"),
                "Невірний результат повинен кидати IllegalArgumentException");
    }

    @Test
    @Order(25)
    @DisplayName("Видалення заявки")
    void testDeleteApplication() throws SQLException {
        Unemployed u = new Unemployed("Видалення Заявки Тест", null, null, null, "активний");
        unemployedCtrl.save(u);
        Vacancy v = new Vacancy("HR Manager", 25000, "HR Agency", "");
        vacancyCtrl.save(v);

        Application app = new Application(u.getId(), v.getId(), null, "очікує");
        vacancyCtrl.createApplication(app);
        int appId = app.getId();
        assertTrue(appId > 0);

        assertDoesNotThrow(() -> vacancyCtrl.deleteApplication(appId));

        List<Application> all = vacancyCtrl.getAllApplications();
        assertTrue(all.stream().noneMatch(a -> a.getId() == appId),
                "Видалена заявка не повинна знаходитись у списку");
    }

    @Test
    @Order(26)
    @DisplayName("Каскадне видалення: видалення безробітного видаляє його заявки")
    void testCascadeDelete_unemployedDeletesApplications() throws SQLException {
        Unemployed u = new Unemployed("Каскад Видалення Тест", null, null, null, "активний");
        unemployedCtrl.save(u);
        Vacancy v = new Vacancy("System Admin", 35000, "IT Dept", "Linux");
        vacancyCtrl.save(v);

        Application app = new Application(u.getId(), v.getId(), null, "очікує");
        vacancyCtrl.createApplication(app);
        int appId = app.getId();

        // Видаляємо безробітного — заявки повинні видалитись каскадно (ON DELETE CASCADE)
        unemployedCtrl.delete(u.getId());

        List<Application> all = vacancyCtrl.getAllApplications();
        assertTrue(all.stream().noneMatch(a -> a.getId() == appId),
                "Заявки безробітного повинні бути видалені каскадно");
    }
}
