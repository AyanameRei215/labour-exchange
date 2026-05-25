package com.labourexchange.view;

import com.labourexchange.controller.UnemployedController;
import com.labourexchange.dao.UnemployedDAO;
import com.labourexchange.model.Education;
import com.labourexchange.model.Unemployed;
import com.labourexchange.model.WorkHistory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * UI-вкладка керування безробітними — CRUD, пошук, деталі.
 */
public class UnemployedTab {

    private final UnemployedController controller = new UnemployedController(new UnemployedDAO());
    private final ObservableList<Unemployed> tableData = FXCollections.observableArrayList();
    private TableView<Unemployed> table;
    private TextField searchField;
    private ComboBox<String> statusFilter;

    // Form fields
    private TextField tfName, tfPhone, tfAddress;
    private DatePicker dpBirth;
    private ComboBox<String> cbStatus;
    private ListView<Education> lvEducation;
    private ListView<WorkHistory> lvWork;
    private Unemployed selected;

    public Node getContent() {
        BorderPane pane = new BorderPane();
        pane.setStyle("-fx-background-color: #1a1d2e;");

        pane.setTop(buildTopBar());

        table = buildTable();
        table.setItems(tableData);

        VBox detailPane = buildDetailPane();
        detailPane.getStyleClass().add("detail-panel");

        SplitPane split = new SplitPane(table, detailPane);
        split.setDividerPositions(0.58);
        pane.setCenter(split);
        pane.setBottom(buildBottomBar());

        loadAll();
        return pane;
    }

    // ── Top Search Bar ──────────────────────────────────────────────────────

    private Node buildTopBar() {
        searchField = new TextField();
        searchField.setPromptText("🔍  Пошук за ПІБ...");
        searchField.setPrefWidth(320);
        searchField.textProperty().addListener((obs, o, n) -> search());

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("всі", "активний", "на співбесіді", "працевлаштований");
        statusFilter.setValue("всі");
        statusFilter.setOnAction(e -> search());
        statusFilter.setPrefWidth(180);

        Label searchLbl = new Label("Пошук:");
        searchLbl.setStyle("-fx-text-fill: #8892b0;");
        Label statusLbl = new Label("Статус:");
        statusLbl.setStyle("-fx-text-fill: #8892b0;");

        HBox bar = new HBox(12, searchLbl, searchField, statusLbl, statusFilter);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("search-bar");
        return bar;
    }

    // ── Table ───────────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private TableView<Unemployed> buildTable() {
        TableView<Unemployed> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setStyle("-fx-border-color: transparent;");

        TableColumn<Unemployed, Integer> colId = new TableColumn<>("#");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(50);
        colId.setMinWidth(40);

        TableColumn<Unemployed, String> colName = new TableColumn<>("ПІБ");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colName.setMinWidth(200);

        TableColumn<Unemployed, String> colPhone = new TableColumn<>("Телефон");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPhone.setMinWidth(130);

        TableColumn<Unemployed, LocalDate> colBirth = new TableColumn<>("Дата нар.");
        colBirth.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        colBirth.setMinWidth(100);

        TableColumn<Unemployed, String> colStatus = new TableColumn<>("Статус");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setMinWidth(140);
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText("  " + item + "  ");
                String bg, fg;
                switch (item) {
                    case "активний"          -> { bg = "#00b89433"; fg = "#00b894"; }
                    case "на співбесіді"     -> { bg = "#ffa50233"; fg = "#ffa502"; }
                    case "працевлаштований"  -> { bg = "#6c63ff33"; fg = "#6c63ff"; }
                    default                  -> { bg = "#ffffff11"; fg = "#ccd6f6"; }
                }
                setStyle("-fx-background-color:" + bg + ";" +
                         "-fx-text-fill:" + fg + ";" +
                         "-fx-font-weight:bold;" +
                         "-fx-background-radius:20;" +
                         "-fx-alignment:center;");
            }
        });

        TableColumn<Unemployed, String> colAddr = new TableColumn<>("Адреса");
        colAddr.setCellValueFactory(new PropertyValueFactory<>("address"));

        tv.getColumns().addAll(colId, colName, colPhone, colStatus, colBirth, colAddr);
        tv.setPlaceholder(new Label("Записів не знайдено"));
        return tv;
    }

    // ── Right Detail Panel ──────────────────────────────────────────────────

    private VBox buildDetailPane() {
        Label title = new Label("Картка безробітного");
        title.getStyleClass().add("section-title");
        title.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 14px; -fx-font-weight: bold;");

        Region divider = new Region();
        divider.setPrefHeight(1);
        divider.setMaxWidth(Double.MAX_VALUE);
        divider.setStyle("-fx-background-color: #2d3561; -fx-margin: 4 0 8 0;");

        tfName    = new TextField(); tfName.setPromptText("Прізвище Ім'я По-батькові *");
        tfPhone   = new TextField(); tfPhone.setPromptText("+380XXXXXXXXX");
        tfAddress = new TextField(); tfAddress.setPromptText("Адреса проживання");
        dpBirth   = new DatePicker();
        dpBirth.setPromptText("Дата народження");

        cbStatus = new ComboBox<>();
        cbStatus.getItems().addAll("активний", "на співбесіді", "працевлаштований");
        cbStatus.setValue("активний");
        cbStatus.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);

        addFormRow(form, 0, "ПІБ *", tfName);
        addFormRow(form, 1, "Телефон", tfPhone);
        addFormRow(form, 2, "Адреса", tfAddress);
        addFormRow(form, 3, "Нар.", dpBirth);
        addFormRow(form, 4, "Статус", cbStatus);

        // Education list
        lvEducation = new ListView<>();
        lvEducation.setPrefHeight(110);
        lvEducation.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Education e, boolean empty) {
                super.updateItem(e, empty);
                setText(empty || e == null ? null : e.toString());
            }
        });

        Button btnAddEd  = new Button("+ Додати освіту");
        Button btnDelEd  = new Button("🗑");
        btnDelEd.setStyle("-fx-background-color: #ff475722; -fx-text-fill: #ff4757; -fx-border-radius: 6; -fx-background-radius: 6;");
        btnAddEd.getStyleClass().addAll("btn-info");
        btnAddEd.setOnAction(e -> addEducationDialog());
        btnDelEd.setOnAction(e -> {
            Education sel = lvEducation.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            try { controller.deleteEducation(sel.getId()); fillForm(selected); }
            catch (Exception ex) { showError(ex.getMessage()); }
        });

        // Work history
        lvWork = new ListView<>();
        lvWork.setPrefHeight(110);
        lvWork.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(WorkHistory w, boolean empty) {
                super.updateItem(w, empty);
                setText(empty || w == null ? null : w.toString());
            }
        });

        Button btnAddWork = new Button("+ Додати досвід");
        Button btnDelWork = new Button("🗑");
        btnDelWork.setStyle("-fx-background-color: #ff475722; -fx-text-fill: #ff4757; -fx-border-radius: 6; -fx-background-radius: 6;");
        btnAddWork.getStyleClass().add("btn-info");
        btnAddWork.setOnAction(e -> addWorkDialog());
        btnDelWork.setOnAction(e -> {
            WorkHistory sel = lvWork.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            try { controller.deleteWorkHistory(sel.getId()); fillForm(selected); }
            catch (Exception ex) { showError(ex.getMessage()); }
        });

        HBox edBtns = new HBox(8, btnAddEd, btnDelEd);
        HBox wkBtns = new HBox(8, btnAddWork, btnDelWork);

        Label edTitle = sectionLabel("📚  Освіта");
        Label wkTitle = sectionLabel("💼  Досвід роботи");

        VBox box = new VBox(10,
                title, divider, form,
                edTitle, lvEducation, edBtns,
                wkTitle, lvWork, wkBtns
        );
        box.setPadding(new Insets(16));

        // Bind table selection → fill form
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, u) -> {
            selected = u;
            fillForm(u);
        });

        return box;
    }

    private void addFormRow(GridPane gp, int row, String labelText, Node control) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-text-fill: #8892b0; -fx-min-width: 70;");
        gp.addRow(row, lbl, control);
        GridPane.setHgrow(control, Priority.ALWAYS);
        if (control instanceof TextField tf) tf.setMaxWidth(Double.MAX_VALUE);
        if (control instanceof DatePicker dp) dp.setMaxWidth(Double.MAX_VALUE);
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 6 0 0 0;");
        return l;
    }

    // ── Bottom CRUD Bar ─────────────────────────────────────────────────────

    private Node buildBottomBar() {
        Button btnNew    = styledBtn("➕  Новий запис", "btn-success");
        Button btnSave   = styledBtn("💾  Зберегти", "btn-primary");
        Button btnDelete = styledBtn("🗑  Видалити", "btn-danger");
        Button btnClear  = styledBtn("✖  Скинути", null);

        btnNew.setOnAction(e -> { clearForm(); table.getSelectionModel().clearSelection(); });
        btnSave.setOnAction(e -> saveUnemployed());
        btnDelete.setOnAction(e -> deleteSelected());
        btnClear.setOnAction(e -> clearForm());

        Label hint = new Label("* — обов'язкові поля");
        hint.setStyle("-fx-text-fill: #3a4070; -fx-font-size: 11px;");

        HBox bar = new HBox(10, btnNew, btnSave, btnDelete, btnClear);
        bar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(bar, Priority.ALWAYS);

        HBox bottom = new HBox(bar);
        HBox.setHgrow(bar, Priority.ALWAYS);
        bottom.getChildren().add(hint);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.getStyleClass().add("bottom-bar");
        return bottom;
    }

    private Button styledBtn(String text, String styleClass) {
        Button b = new Button(text);
        b.setPrefHeight(34);
        if (styleClass != null) b.getStyleClass().add(styleClass);
        return b;
    }

    // ── Business Logic ──────────────────────────────────────────────────────

    private void fillForm(Unemployed u) {
        if (u == null) { clearForm(); return; }
        tfName.setText(u.getFullName() != null ? u.getFullName() : "");
        tfPhone.setText(u.getPhone() != null ? u.getPhone() : "");
        tfAddress.setText(u.getAddress() != null ? u.getAddress() : "");
        dpBirth.setValue(u.getBirthDate());
        cbStatus.setValue(u.getStatus() != null ? u.getStatus() : "активний");

        try {
            Unemployed full = controller.getById(u.getId());
            lvEducation.setItems(FXCollections.observableArrayList(full.getEducationList()));
            lvWork.setItems(FXCollections.observableArrayList(full.getWorkHistoryList()));
        } catch (SQLException ex) {
            showError("Помилка завантаження деталей: " + ex.getMessage());
        }
    }

    private void clearForm() {
        tfName.clear(); tfPhone.clear(); tfAddress.clear();
        dpBirth.setValue(null);
        cbStatus.setValue("активний");
        lvEducation.getItems().clear();
        lvWork.getItems().clear();
        selected = null;
    }

    private void saveUnemployed() {
        try {
            Unemployed u = selected != null ? selected : new Unemployed();
            u.setFullName(tfName.getText().trim());
            u.setPhone(tfPhone.getText().trim());
            u.setAddress(tfAddress.getText().trim());
            u.setBirthDate(dpBirth.getValue());
            u.setStatus(cbStatus.getValue());

            if (selected == null) controller.save(u);
            else                  controller.update(u);

            loadAll();
            showInfo("✅  Збережено успішно!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelected() {
        Unemployed u = table.getSelectionModel().getSelectedItem();
        if (u == null) { showError("Оберіть запис для видалення"); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Видалити «" + u.getFullName() + "»? Разом з освітою, досвідом і заявками.", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Підтвердити видалення");
        styleDialog(confirm);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try { controller.delete(u.getId()); clearForm(); loadAll(); }
                catch (SQLException ex) { showError(ex.getMessage()); }
            }
        });
    }

    private void addEducationDialog() {
        if (selected == null) { showError("Спочатку збережіть або оберіть безробітного"); return; }
        Dialog<Education> dlg = new Dialog<>();
        dlg.setTitle("Додати освіту");
        dlg.setHeaderText(null);

        TextField inst = tf("Назва навчального закладу");
        TextField deg  = tf("Ступінь (бакалавр, магістр, мол.спеціаліст...)");
        Spinner<Integer> year = new Spinner<>(1950, 2030, LocalDate.now().getYear());
        year.setEditable(true);
        year.setMaxWidth(Double.MAX_VALUE);

        GridPane gp = formGrid();
        gp.addRow(0, lbl("Заклад *:"), inst);
        gp.addRow(1, lbl("Ступінь:"), deg);
        gp.addRow(2, lbl("Рік:"), year);
        dlg.getDialogPane().setContent(gp);
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/com/labourexchange/css/styles.css").toExternalForm());
        dlg.getDialogPane().setStyle("-fx-background-color: #1e213a;");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> btn == ButtonType.OK
                ? new Education(selected.getId(), inst.getText().trim(), deg.getText().trim(), year.getValue())
                : null);

        dlg.showAndWait().ifPresent(e -> {
            try { controller.addEducation(e); fillForm(selected); }
            catch (Exception ex) { showError(ex.getMessage()); }
        });
    }

    private void addWorkDialog() {
        if (selected == null) { showError("Спочатку збережіть або оберіть безробітного"); return; }
        Dialog<WorkHistory> dlg = new Dialog<>();
        dlg.setTitle("Додати досвід роботи");
        dlg.setHeaderText(null);

        TextField comp = tf("Назва компанії");
        TextField pos  = tf("Посада");
        Spinner<Integer> yrs = new Spinner<>(0, 50, 1);
        yrs.setEditable(true);
        yrs.setMaxWidth(Double.MAX_VALUE);

        GridPane gp = formGrid();
        gp.addRow(0, lbl("Компанія *:"), comp);
        gp.addRow(1, lbl("Посада:"), pos);
        gp.addRow(2, lbl("Років:"), yrs);
        dlg.getDialogPane().setContent(gp);
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/com/labourexchange/css/styles.css").toExternalForm());
        dlg.getDialogPane().setStyle("-fx-background-color: #1e213a;");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> btn == ButtonType.OK
                ? new WorkHistory(selected.getId(), comp.getText().trim(), pos.getText().trim(), yrs.getValue())
                : null);

        dlg.showAndWait().ifPresent(wh -> {
            try { controller.addWorkHistory(wh); fillForm(selected); }
            catch (Exception ex) { showError(ex.getMessage()); }
        });
    }

    private void search() {
        try {
            String query = searchField.getText();
            String status = statusFilter.getValue();
            List<Unemployed> list;
            if (status != null && !status.equals("всі")) {
                list = controller.searchByStatus(status);
                if (!query.isBlank()) {
                    String q = query.toLowerCase();
                    list = list.stream().filter(u -> u.getFullName().toLowerCase().contains(q)).toList();
                }
            } else {
                list = controller.searchByName(query);
            }
            tableData.setAll(list);
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void loadAll() {
        try { tableData.setAll(controller.getAll()); }
        catch (SQLException ex) { showError(ex.getMessage()); }
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private TextField tf(String prompt) {
        TextField t = new TextField();
        t.setPromptText(prompt);
        t.setMaxWidth(Double.MAX_VALUE);
        return t;
    }

    private Label lbl(String text) {
        Label l = new Label(text);
        l.setMinWidth(90);
        return l;
    }

    private GridPane formGrid() {
        GridPane gp = new GridPane();
        gp.setHgap(10); gp.setVgap(10);
        gp.setPadding(new Insets(10));
        gp.setMinWidth(420);
        ColumnConstraints c1 = new ColumnConstraints(100);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        gp.getColumnConstraints().addAll(c1, c2);
        return gp;
    }

    private void styleDialog(Alert a) {
        javafx.scene.control.DialogPane dp = a.getDialogPane();
        String css = getClass().getResource("/com/labourexchange/css/styles.css").toExternalForm();
        dp.getStylesheets().add(css);
        dp.setStyle("-fx-background-color: #1e213a;");
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle("Помилка");
        a.setHeaderText(null);
        styleDialog(a);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setTitle("Інформація");
        a.setHeaderText(null);
        styleDialog(a);
        a.showAndWait();
    }
}
