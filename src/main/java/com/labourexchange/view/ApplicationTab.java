package com.labourexchange.view;

import com.labourexchange.controller.VacancyController;
import com.labourexchange.dao.UnemployedDAO;
import com.labourexchange.dao.VacancyDAO;
import com.labourexchange.model.Application;
import com.labourexchange.model.Unemployed;
import com.labourexchange.model.Vacancy;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * UI-вкладка заявок на вакансії (зв'язок безробітний ↔ вакансія).
 */
public class ApplicationTab {

    private final VacancyController controller   = new VacancyController(new VacancyDAO());
    private final UnemployedDAO      unemployedDAO = new UnemployedDAO();
    private final ObservableList<Application> tableData = FXCollections.observableArrayList();

    private TableView<Application> table;
    private ComboBox<Unemployed> cbUnemployed;
    private ComboBox<Vacancy>    cbVacancy;
    private DatePicker           dpInterview;
    private ComboBox<String>     cbResult;
    private ComboBox<String>     cbFilterResult;
    private TextField            tfSearch;

    public Node getContent() {
        BorderPane pane = new BorderPane();
        pane.setStyle("-fx-background-color: #1a1d2e;");

        pane.setTop(buildTopBar());
        table = buildTable();
        table.setItems(tableData);
        pane.setCenter(table);
        pane.setBottom(buildBottomBar());

        loadAll();
        return pane;
    }

    private Node buildTopBar() {
        tfSearch = new TextField();
        tfSearch.setPromptText("🔍  Фільтр за ім'ям або вакансією...");
        tfSearch.setPrefWidth(280);
        tfSearch.textProperty().addListener((obs, o, n) -> applyFilter());

        cbFilterResult = new ComboBox<>();
        cbFilterResult.getItems().addAll("всі", "очікує", "прийнято", "відмовлено");
        cbFilterResult.setValue("всі");
        cbFilterResult.setPrefWidth(160);
        cbFilterResult.setOnAction(e -> applyFilter());

        Label l1 = new Label("Пошук:"); l1.setStyle("-fx-text-fill: #8892b0;");
        Label l2 = new Label("Результат:"); l2.setStyle("-fx-text-fill: #8892b0;");

        HBox bar = new HBox(12, l1, tfSearch, l2, cbFilterResult);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("search-bar");
        return bar;
    }

    @SuppressWarnings("unchecked")
    private TableView<Application> buildTable() {
        TableView<Application> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setStyle("-fx-border-color: transparent;");

        TableColumn<Application, Integer> colId = new TableColumn<>("#");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(50); colId.setMinWidth(40);

        TableColumn<Application, String> colPerson = new TableColumn<>("Кандидат");
        colPerson.setCellValueFactory(new PropertyValueFactory<>("unemployedName"));
        colPerson.setMinWidth(200);

        TableColumn<Application, String> colVac = new TableColumn<>("Вакансія");
        colVac.setCellValueFactory(new PropertyValueFactory<>("vacancyTitle"));
        colVac.setMinWidth(200);

        TableColumn<Application, LocalDate> colDate = new TableColumn<>("Дата співбесіди");
        colDate.setCellValueFactory(new PropertyValueFactory<>("interviewDate"));
        colDate.setMinWidth(130);

        TableColumn<Application, String> colResult = new TableColumn<>("Результат");
        colResult.setCellValueFactory(new PropertyValueFactory<>("result"));
        colResult.setMinWidth(130);
        colResult.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText("  " + item + "  ");
                String bg, fg;
                switch (item) {
                    case "прийнято"   -> { bg = "#00b89433"; fg = "#00b894"; }
                    case "відмовлено" -> { bg = "#ff475733"; fg = "#ff4757"; }
                    default           -> { bg = "#ffa50233"; fg = "#ffa502"; }
                }
                setStyle("-fx-background-color:" + bg + ";" +
                         "-fx-text-fill:" + fg + ";" +
                         "-fx-font-weight:bold;" +
                         "-fx-background-radius:20;" +
                         "-fx-alignment:center;");
            }
        });

        tv.getColumns().addAll(colId, colPerson, colVac, colDate, colResult);
        tv.setPlaceholder(new Label("Заявок не знайдено"));
        return tv;
    }

    private Node buildBottomBar() {
        // Form row
        cbUnemployed = new ComboBox<>();
        cbUnemployed.setPromptText("Кандидат");
        cbUnemployed.setPrefWidth(220);
        cbUnemployed.setConverter(personConverter());

        cbVacancy = new ComboBox<>();
        cbVacancy.setPromptText("Вакансія");
        cbVacancy.setPrefWidth(220);
        cbVacancy.setConverter(vacancyConverter());

        dpInterview = new DatePicker(LocalDate.now());
        dpInterview.setPrefWidth(150);

        cbResult = new ComboBox<>();
        cbResult.getItems().addAll("очікує", "прийнято", "відмовлено");
        cbResult.setValue("очікує");
        cbResult.setPrefWidth(140);

        loadCombos();

        Button btnAdd    = btn("➕  Подати заявку",     "btn-success");
        Button btnUpdate = btn("✏  Змінити результат", "btn-warning");
        Button btnDelete = btn("🗑  Видалити",          "btn-danger");
        Button btnRefresh= btn("🔄  Оновити списки",   null);

        btnAdd.setOnAction(e -> addApplication());
        btnUpdate.setOnAction(e -> updateResult());
        btnDelete.setOnAction(e -> deleteApplication());
        btnRefresh.setOnAction(e -> loadCombos());

        Label l1 = stLbl("Кандидат:");
        Label l2 = stLbl("Вакансія:");
        Label l3 = stLbl("Дата:");
        Label l4 = stLbl("Результат:");

        HBox formRow = new HBox(10, l1, cbUnemployed, l2, cbVacancy, l3, dpInterview, l4, cbResult, btnRefresh);
        formRow.setAlignment(Pos.CENTER_LEFT);
        formRow.setStyle("-fx-padding: 0 0 8 0;");

        HBox btnRow = new HBox(10, btnAdd, btnUpdate, btnDelete);
        btnRow.setAlignment(Pos.CENTER_LEFT);

        VBox bar = new VBox(8, formRow, btnRow);
        bar.getStyleClass().add("bottom-bar");
        return bar;
    }

    private void addApplication() {
        Unemployed u = cbUnemployed.getValue();
        Vacancy    v = cbVacancy.getValue();
        if (u == null || v == null) { showError("Оберіть кандидата та вакансію"); return; }
        try {
            Application a = new Application(u.getId(), v.getId(), dpInterview.getValue(), cbResult.getValue());
            controller.createApplication(a);
            loadAll(); showInfo("✅  Заявку подано!");
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void deleteApplication() {
        Application a = table.getSelectionModel().getSelectedItem();
        if (a == null) { showError("Оберіть заявку для видалення"); return; }
        Alert c = new Alert(Alert.AlertType.CONFIRMATION, "Видалити заявку?", ButtonType.YES, ButtonType.NO);
        c.setHeaderText("Підтвердити видалення");
        c.getDialogPane().setStyle("-fx-background-color: #1e213a;");
        c.showAndWait().ifPresent(b -> {
            if (b == ButtonType.YES) {
                try { controller.deleteApplication(a.getId()); loadAll(); }
                catch (SQLException ex) { showError(ex.getMessage()); }
            }
        });
    }

    private void updateResult() {
        Application a = table.getSelectionModel().getSelectedItem();
        if (a == null) { showError("Оберіть заявку для зміни результату"); return; }
        try { controller.updateApplicationResult(a.getId(), cbResult.getValue()); loadAll(); }
        catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void loadAll() {
        try { tableData.setAll(controller.getAllApplications()); applyFilter(); }
        catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void applyFilter() {
        try {
            List<Application> all = controller.getAllApplications();
            String q = tfSearch.getText().toLowerCase();
            String res = cbFilterResult.getValue();

            var filtered = all.stream()
                .filter(a -> q.isBlank() ||
                    (a.getUnemployedName() != null && a.getUnemployedName().toLowerCase().contains(q)) ||
                    (a.getVacancyTitle()   != null && a.getVacancyTitle().toLowerCase().contains(q)))
                .filter(a -> "всі".equals(res) || res.equals(a.getResult()))
                .toList();
            tableData.setAll(filtered);
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void loadCombos() {
        try {
            cbUnemployed.setItems(FXCollections.observableArrayList(unemployedDAO.findAll()));
            cbVacancy.setItems(FXCollections.observableArrayList(controller.getAll()));
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private StringConverter<Unemployed> personConverter() {
        return new StringConverter<>() {
            public String toString(Unemployed u) { return u == null ? "" : u.getFullName(); }
            public Unemployed fromString(String s) { return null; }
        };
    }

    private StringConverter<Vacancy> vacancyConverter() {
        return new StringConverter<>() {
            public String toString(Vacancy v) {
                return v == null ? "" : v.getJobTitle() + (v.getEmployerName() != null ? " · " + v.getEmployerName() : "");
            }
            public Vacancy fromString(String s) { return null; }
        };
    }

    private Label stLbl(String t) { Label l = new Label(t); l.setStyle("-fx-text-fill: #8892b0;"); return l; }
    private Button btn(String text, String cls) {
        Button b = new Button(text); b.setPrefHeight(34);
        if (cls != null) b.getStyleClass().add(cls); return b;
    }
    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle("Помилка");
        a.setHeaderText(null);
        a.getDialogPane().getStylesheets().add(getClass().getResource("/com/labourexchange/css/styles.css").toExternalForm());
        a.getDialogPane().setStyle("-fx-background-color: #1e213a;");
        a.showAndWait();
    }
    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setTitle("Інформація");
        a.setHeaderText(null);
        a.getDialogPane().getStylesheets().add(getClass().getResource("/com/labourexchange/css/styles.css").toExternalForm());
        a.getDialogPane().setStyle("-fx-background-color: #1e213a;");
        a.showAndWait();
    }
}
