package com.labourexchange.view;

import com.labourexchange.controller.VacancyController;
import com.labourexchange.dao.VacancyDAO;
import com.labourexchange.model.Vacancy;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.sql.SQLException;

/**
 * UI-вкладка управління вакансіями.
 */
public class VacancyTab {

    private final VacancyController controller = new VacancyController(new VacancyDAO());
    private final ObservableList<Vacancy> tableData = FXCollections.observableArrayList();
    private TableView<Vacancy> table;
    private TextField searchField;
    private Spinner<Integer> salaryFilter;

    // Form fields
    private TextField tfTitle, tfEmployer;
    private TextArea  taRequirements;
    private Spinner<Integer> spSalary;
    private Vacancy selected;

    public Node getContent() {
        BorderPane pane = new BorderPane();
        pane.setStyle("-fx-background-color: #1a1d2e;");

        pane.setTop(buildTopBar());

        table = buildTable();
        table.setItems(tableData);

        VBox detail = buildDetailPane();
        detail.getStyleClass().add("detail-panel");

        SplitPane split = new SplitPane(table, detail);
        split.setDividerPositions(0.58);
        pane.setCenter(split);
        pane.setBottom(buildBottomBar());

        loadAll();
        return pane;
    }

    private Node buildTopBar() {
        searchField = new TextField();
        searchField.setPromptText("🔍  Пошук за посадою або компанією...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, o, n) -> search());

        salaryFilter = new Spinner<>(0, 999999, 0, 1000);
        salaryFilter.setEditable(true);
        salaryFilter.setPrefWidth(130);
        salaryFilter.valueProperty().addListener((obs, o, n) -> search());

        Label lbl1 = new Label("Пошук:");
        lbl1.setStyle("-fx-text-fill: #8892b0;");
        Label lbl2 = new Label("Мін. зарплата (грн):");
        lbl2.setStyle("-fx-text-fill: #8892b0;");

        HBox bar = new HBox(12, lbl1, searchField, lbl2, salaryFilter);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("search-bar");
        return bar;
    }

    @SuppressWarnings("unchecked")
    private TableView<Vacancy> buildTable() {
        TableView<Vacancy> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setStyle("-fx-border-color: transparent;");

        TableColumn<Vacancy, Integer> colId = new TableColumn<>("#");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(50); colId.setMinWidth(40);

        TableColumn<Vacancy, String> colTitle = new TableColumn<>("Посада");
        colTitle.setCellValueFactory(new PropertyValueFactory<>("jobTitle"));
        colTitle.setMinWidth(200);

        TableColumn<Vacancy, String> colEmployer = new TableColumn<>("Компанія");
        colEmployer.setCellValueFactory(new PropertyValueFactory<>("employerName"));
        colEmployer.setMinWidth(160);

        TableColumn<Vacancy, Integer> colSalary = new TableColumn<>("Зарплата (грн)");
        colSalary.setCellValueFactory(new PropertyValueFactory<>("salary"));
        colSalary.setMinWidth(130);
        colSalary.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(String.format("%,d грн", item).replace(',', ' '));
                String color = item >= 50000 ? "#00b894" : item >= 25000 ? "#ffa502" : "#8892b0";
                setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
            }
        });

        TableColumn<Vacancy, String> colReq = new TableColumn<>("Вимоги");
        colReq.setCellValueFactory(new PropertyValueFactory<>("requirements"));

        tv.getColumns().addAll(colId, colTitle, colEmployer, colSalary, colReq);
        tv.setPlaceholder(new Label("Вакансій не знайдено"));
        return tv;
    }

    private VBox buildDetailPane() {
        Label title = new Label("Картка вакансії");
        title.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 14px; -fx-font-weight: bold;");

        Region divider = new Region();
        divider.setPrefHeight(1); divider.setMaxWidth(Double.MAX_VALUE);
        divider.setStyle("-fx-background-color: #2d3561;");

        tfTitle    = tf("Назва посади *");
        tfEmployer = tf("Назва роботодавця");
        spSalary   = new Spinner<>(0, 999999, 0, 500);
        spSalary.setEditable(true);
        spSalary.setMaxWidth(Double.MAX_VALUE);

        taRequirements = new TextArea();
        taRequirements.setPromptText("Вимоги до кандидата (мови, досвід, освіта...)");
        taRequirements.setPrefRowCount(5);
        taRequirements.setWrapText(true);

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints(90);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c1, c2);

        form.addRow(0, lbl("Посада *:"), tfTitle);
        form.addRow(1, lbl("Зарплата:"), spSalary);
        form.addRow(2, lbl("Компанія:"), tfEmployer);

        GridPane.setHgrow(tfTitle, Priority.ALWAYS);
        GridPane.setHgrow(spSalary, Priority.ALWAYS);
        GridPane.setHgrow(tfEmployer, Priority.ALWAYS);

        Label reqLbl = new Label("📋  Вимоги:");
        reqLbl.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 6 0 0 0;");

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, v) -> {
            selected = v; fillForm(v);
        });

        VBox box = new VBox(10, title, divider, form, reqLbl, taRequirements);
        box.setPadding(new Insets(16));
        return box;
    }

    private Node buildBottomBar() {
        Button btnNew    = btn("➕  Нова вакансія", "btn-success");
        Button btnSave   = btn("💾  Зберегти",      "btn-primary");
        Button btnDelete = btn("🗑  Видалити",       "btn-danger");
        Button btnClear  = btn("✖  Скинути",        null);

        btnNew.setOnAction(e -> { clearForm(); table.getSelectionModel().clearSelection(); });
        btnSave.setOnAction(e -> save());
        btnDelete.setOnAction(e -> delete());
        btnClear.setOnAction(e -> clearForm());

        HBox bar = new HBox(10, btnNew, btnSave, btnDelete, btnClear);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("bottom-bar");
        return bar;
    }

    private void fillForm(Vacancy v) {
        if (v == null) { clearForm(); return; }
        tfTitle.setText(v.getJobTitle() != null ? v.getJobTitle() : "");
        spSalary.getValueFactory().setValue(v.getSalary());
        tfEmployer.setText(v.getEmployerName() != null ? v.getEmployerName() : "");
        taRequirements.setText(v.getRequirements() != null ? v.getRequirements() : "");
    }

    private void clearForm() {
        tfTitle.clear(); tfEmployer.clear(); taRequirements.clear();
        spSalary.getValueFactory().setValue(0);
        selected = null;
    }

    private void save() {
        try {
            Vacancy v = selected != null ? selected : new Vacancy();
            v.setJobTitle(tfTitle.getText().trim());
            v.setSalary(spSalary.getValue());
            v.setEmployerName(tfEmployer.getText().trim());
            v.setRequirements(taRequirements.getText().trim());

            if (selected == null) controller.save(v);
            else                  controller.update(v);

            loadAll(); showInfo("✅  Вакансію збережено!");
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void delete() {
        Vacancy v = table.getSelectionModel().getSelectedItem();
        if (v == null) { showError("Оберіть вакансію для видалення"); return; }
        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
                "Видалити вакансію «" + v.getJobTitle() + "»?", ButtonType.YES, ButtonType.NO);
        c.setHeaderText("Підтвердити видалення");
        c.getDialogPane().setStyle("-fx-background-color: #1e213a;");
        c.showAndWait().ifPresent(b -> {
            if (b == ButtonType.YES) {
                try { controller.delete(v.getId()); clearForm(); loadAll(); }
                catch (SQLException ex) { showError(ex.getMessage()); }
            }
        });
    }

    private void search() {
        try {
            String q = searchField.getText();
            int minSal = salaryFilter.getValue();
            var list = controller.searchByTitle(q);
            if (minSal > 0) list = list.stream().filter(v -> v.getSalary() >= minSal).toList();
            tableData.setAll(list);
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void loadAll() {
        try { tableData.setAll(controller.getAll()); }
        catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private TextField tf(String prompt) {
        TextField t = new TextField(); t.setPromptText(prompt); t.setMaxWidth(Double.MAX_VALUE); return t;
    }
    private Label lbl(String t) { Label l = new Label(t); l.setMinWidth(80); return l; }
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
