# Біржа праці — Система обліку безробітних

> **Курсова робота** · КПІ ім. Ігоря Сікорського · Факультет ФІОТ  
> Дисципліна: Інженерія програмного забезпечення · 2026

---

## Технологічний стек

| Компонент | Технологія |
|-----------|-----------|
| Мова | Java 17 |
| GUI | JavaFX 21 |
| БД | SQLite (sqlite-jdbc 3.45) |
| Архітектура | MVC + DAO |
| Тестування | JUnit 5 |
| Збірка | Maven |
| IDE | IntelliJ IDEA |

---

## Запуск в IntelliJ IDEA (покрокова інструкція)

### Крок 1 — Вимоги
- **Java JDK 17+** → https://adoptium.net  
  _(перевірити: `java -version` у терміналі)_
- **IntelliJ IDEA** (Community або Ultimate) — безкоштовна Community підходить
- **Git** (опціонально)

### Крок 2 — Відкрити проект
1. Розпакувати архів `labour-exchange.zip` у зручне місце (наприклад, `C:\projects\`)
2. Запустити IntelliJ IDEA
3. **File → Open...** → вибрати папку `labour-exchange` (де лежить `pom.xml`)
4. IDEA автоматично розпізнає Maven-проект → натиснути **Trust Project**
5. Зачекати поки IDEA завантажить залежності (Maven auto-import)

### Крок 3 — Налаштувати JDK
1. **File → Project Structure → Project**
2. SDK → вибрати JDK 17 (або натиснути **Add SDK → Download JDK** якщо не встановлено)
3. Language Level → 17
4. **Apply → OK**

### Крок 4 — Запустити програму
**Спосіб 1 (Maven — рекомендовано):**
- Відкрити вікно Maven (правий бік або View → Tool Windows → Maven)
- `Plugins → javafx → javafx:run` → двічі клікнути

**Спосіб 2 (Run Configuration):**
1. **Run → Edit Configurations → + → Application**
2. Main class: `com.labourexchange.Main`
3. VM Options: `--module-path "шлях/до/javafx-sdk/lib" --add-modules javafx.controls,javafx.fxml`
   _(якщо JavaFX SDK встановлено окремо)_
4. **Apply → Run**

**Спосіб 3 (найпростіший через Maven):**

У терміналі в папці проекту:
```
mvn javafx:run
```

### Крок 5 — Запустити тести
```
mvn test
```
або у IDEA: правий клік на `LabourExchangeTest.java` → **Run Tests**

---

## База даних

Файл `labour_exchange.db` (SQLite) створюється **автоматично** при першому запуску  
в директорії звідки запускається програма.

### Таблиці:
| Таблиця | Опис |
|---------|------|
| `Unemployed` | Особові картки безробітних |
| `Vacancies` | Відкриті вакансії |
| `Education` | Освіта (1:N до Unemployed) |
| `Work_History` | Досвід роботи (1:N до Unemployed) |
| `Applications` | Заявки на вакансії (M:N) |

---

## Структура проекту

```
labour-exchange/
├── pom.xml                          ← Maven конфігурація
├── README.md                        ← Цей файл
└── src/
    ├── main/
    │   ├── java/com/labourexchange/
    │   │   ├── Main.java            ← Точка входу JavaFX
    │   │   ├── model/               ← POJO-моделі (Unemployed, Vacancy...)
    │   │   ├── dao/                 ← Data Access Objects (SQL-запити)
    │   │   ├── controller/          ← Бізнес-логіка + валідація
    │   │   └── view/                ← JavaFX UI компоненти
    │   └── resources/
    │       └── com/labourexchange/
    │           └── css/styles.css   ← Тема оформлення (Dark Theme)
    └── test/
        └── java/com/labourexchange/
            └── LabourExchangeTest.java ← JUnit 5 тести
```

---

## Функціонал

### Дашборд
- Статистичні картки (всього, активних, працевлаштованих, на співбесіді)
- Кількість вакансій і заявок
- Гістограма розподілу за статусом
- Топ-5 вакансій за зарплатою

### Безробітні
- Повний CRUD (створення / редагування / видалення)
- Пошук за ПІБ у реальному часі
- Фільтрація за статусом
- Управління освітою (добавити / видалити)
- Управління досвідом роботи
- Підтвердження перед видаленням (каскадне)

### Вакансії
- Повний CRUD з TextArea для вимог
- Пошук за назвою посади
- Фільтр за мінімальною зарплатою (Spinner)
- Кольорове відображення зарплати (зелений/жовтий/сірий)

### Заявки
- Подача заявки (кандидат + вакансія + дата + результат)
- Зміна статусу заявки (очікує / прийнято / відмовлено)
- Пошук та фільтрація за результатом
- Кольорові бейджі статусів

---

## Архітектурні рішення

| Патерн | Де використовується |
|--------|---------------------|
| **MVC** | Main → View → Controller → DAO |
| **DAO** | `UnemployedDAO`, `VacancyDAO` — ізоляція SQL |
| **Singleton** | `DatabaseManager` — одне з'єднання з БД |
| **IoC / DI** | Controller отримує DAO через конструктор |
| **Composition** | `Unemployed` має `List<Education>`, `List<WorkHistory>` |

### Принципи SOLID:
- **S** — `DatabaseManager` відповідає лише за з'єднання
- **O** — DAO легко розширити новими методами пошуку
- **L** — Підкласи не порушують контракти
- **I** — Невеликі, фокусовані інтерфейси
- **D** — Controller залежить від DAO (абстракція), не від реалізації

---

## Тести (JUnit 5)

**26 тестів**, згруповані за функціональними блоками.  
Кожен запуск використовує **ізольовану in-memory SQLite базу** (`jdbc:sqlite::memory:`) —  
жодного тимчасового файлу на диску, повна незалежність між запусками.

```
mvn test
# Expected: Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
```

### Unemployed — базові CRUD операції (тести 1–10)
| # | Тест | Що перевіряє |
|---|------|--------------|
| 1 | `testSaveUnemployed_valid` | Збереження коректного запису, присвоєння ID |
| 2 | `testSaveUnemployed_emptyName` | Порожнє ПІБ → `IllegalArgumentException` |
| 3 | `testSaveUnemployed_shortName` | ПІБ коротше 5 символів → виняток |
| 4 | `testSaveUnemployed_invalidPhone` | Невірний формат телефону → виняток |
| 5 | `testSearchByName` | Пошук за частиною імені повертає правильні записи |
| 6 | `testSearchByName_empty` | Порожній запит повертає всіх безробітних |
| 7 | `testUpdateUnemployed` | Оновлення статусу зберігається в БД |
| 8 | `testDeleteUnemployed` | Видалений запис більше не знаходиться |
| 9 | `testDeleteUnemployed_invalidId` | Від'ємний ID → `IllegalArgumentException` |
| 10 | `testSearchByStatus` | Фільтр за статусом повертає лише відповідні записи |

### Education — освіта безробітного (тести 11–13)
| # | Тест | Що перевіряє |
|---|------|--------------|
| 11 | `testAddEducation` | Додавання освіти, завантаження через `getById` |
| 12 | `testAddEducation_emptyInstitution` | Порожня назва закладу → виняток |
| 13 | `testDeleteEducation` | Видалення запису освіти, список стає порожнім |

### Vacancy — вакансії (тести 14–19)
| # | Тест | Що перевіряє |
|---|------|--------------|
| 14 | `testSaveVacancy_valid` | Збереження вакансії, присвоєння ID |
| 15 | `testSaveVacancy_emptyTitle` | Порожня назва посади → виняток |
| 16 | `testSaveVacancy_negativeSalary` | Від'ємна зарплата → виняток |
| 17 | `testSearchVacancyByTitle` | Пошук за назвою посади |
| 18 | `testSearchVacancyBySalary` | Фільтр за мінімальною зарплатою |
| 19 | `testDeleteVacancy` | Видалена вакансія відсутня у списку |

### Application — заявки на вакансії M:N (тести 20–26)
| # | Тест | Що перевіряє |
|---|------|--------------|
| 20 | `testCreateApplication` | Створення заявки, присвоєння ID |
| 21 | `testGetAllApplications` | Список заявок не порожній після створення |
| 22 | `testGetApplicationsByUnemployed` | Заявки фільтруються по конкретному безробітному |
| 23 | `testUpdateApplicationResult_accepted` | Зміна результату на «прийнято», перевірка в БД |
| 24 | `testUpdateApplicationResult_invalid` | Недопустимий результат → `IllegalArgumentException` |
| 25 | `testDeleteApplication` | Видалена заявка відсутня у списку |
| 26 | `testCascadeDelete_unemployedDeletesApplications` | `ON DELETE CASCADE`: видалення безробітного каскадно видаляє його заявки |

