package com.labourexchange.view;

import com.labourexchange.dao.DatabaseManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Вкладка-дашборд: відображає агреговану статистику системи.
 * Використовує прямі SQL-агрегації для ефективного збору даних.
 */
public class DashboardTab {

    private VBox root;
    private Label lblTotal, lblActive, lblEmployed, lblInterview, lblVacancies, lblApplications;
    private VBox statusChartBox;
    private VBox salaryChartBox;
    private Label lblUpdated;

    public DashboardTab() {
        root = new VBox();
        root.setStyle("-fx-background-color: #1a1d2e;");
        buildUI();
    }

    public Node getContent() {
        return root;
    }

    private void buildUI() {
        lblUpdated = new Label("Оновлення...");
        lblUpdated.setStyle("-fx-text-fill: #3a4070; -fx-font-size: 11px;");

        // ── Stat card labels ──────────────────────────────
        lblTotal        = statNumber("0");
        lblActive       = statNumber("0");
        lblEmployed     = statNumber("0");
        lblInterview    = statNumber("0");
        lblVacancies    = statNumber("0");
        lblApplications = statNumber("0");

        // ── GridPane: 3 cols × 2 rows, equal sizing ───────
        GridPane grid = new GridPane();
        grid.setHgap(24);
        grid.setVgap(24);
        grid.setPadding(new Insets(24, 28, 20, 28));

        // All columns equal width
        for (int i = 0; i < 3; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(33.333);
            col.setFillWidth(true);
            grid.getColumnConstraints().add(col);
        }
        // Both rows equal height
        for (int i = 0; i < 2; i++) {
            RowConstraints row = new RowConstraints();
            row.setPrefHeight(140);
            row.setMinHeight(130);
            row.setMaxHeight(160);
            grid.getRowConstraints().add(row);
        }

        grid.add(buildCard("👥", "Всього безробітних", lblTotal,       "#6c63ff"), 0, 0);
        grid.add(buildCard("✅", "Активних",           lblActive,      "#00b894"), 1, 0);
        grid.add(buildCard("🏢", "Працевлаштованих",   lblEmployed,    "#2980b9"), 2, 0);
        grid.add(buildCard("🗓", "На співбесіді",       lblInterview,   "#ffa502"), 0, 1);
        grid.add(buildCard("💼", "Вакансій в базі",    lblVacancies,   "#ff4757"), 1, 1);
        grid.add(buildCard("📋", "Заявок подано",      lblApplications,"#a55eea"), 2, 1);

        // ── Bottom analytics ──────────────────────────────
        Label chartsTitle = new Label("Аналітика");
        chartsTitle.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 15px; -fx-font-weight: bold;");
        HBox chartsTitleBox = new HBox(chartsTitle);
        chartsTitleBox.setPadding(new Insets(4, 24, 8, 24));

        statusChartBox = new VBox(8);
        statusChartBox.setPadding(new Insets(16));
        statusChartBox.setStyle("-fx-background-color: #1e213a; -fx-background-radius: 12; -fx-border-color: #2d3561; -fx-border-radius: 12; -fx-border-width: 1;");

        salaryChartBox = new VBox(8);
        salaryChartBox.setPadding(new Insets(16));
        salaryChartBox.setStyle("-fx-background-color: #1e213a; -fx-background-radius: 12; -fx-border-color: #2d3561; -fx-border-radius: 12; -fx-border-width: 1;");

        HBox chartsRow = new HBox(16, statusChartBox, salaryChartBox);
        chartsRow.setPadding(new Insets(0, 24, 24, 24));
        HBox.setHgrow(statusChartBox, Priority.ALWAYS);
        HBox.setHgrow(salaryChartBox, Priority.ALWAYS);

        root.getChildren().addAll(grid, chartsTitleBox, chartsRow);
        VBox.setVgrow(chartsRow, Priority.ALWAYS);
    }

    private VBox buildCard(String emoji, String labelText, Label valueLabel, String accentColor) {
        Label emojiLbl = new Label(emoji);
        emojiLbl.setFont(Font.font(28));

        Label name = new Label(labelText);
        name.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 12px;");

        valueLabel.setStyle("-fx-text-fill: " + accentColor + "; -fx-font-size: 38px; -fx-font-weight: bold;");

        // Accent bar at bottom
        Region accent = new Region();
        accent.setPrefHeight(3);
        accent.setMaxWidth(Double.MAX_VALUE);
        accent.setStyle("-fx-background-color: " + accentColor + "; -fx-background-radius: 2;");

        VBox card = new VBox(4, emojiLbl, valueLabel, name, accent);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18, 20, 14, 20));
        card.getStyleClass().add("stat-card");
        card.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        GridPane.setFillWidth(card, true);
        GridPane.setFillHeight(card, true);
        return card;
    }

    private Label statNumber(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", FontWeight.BOLD, 38));
        return l;
    }

    /** Refresh all stats and charts from DB */
    public void refresh() {
        Connection conn = DatabaseManager.getInstance().getConnection();
        try {
            refreshCounts(conn);
            refreshStatusChart(conn);
            refreshSalaryChart(conn);
            lblUpdated.setText("Оновлено: " + java.time.LocalTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void refreshCounts(Connection conn) throws SQLException {
        // Total unemployed
        try (ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM Unemployed")) {
            lblTotal.setText(rs.next() ? String.valueOf(rs.getInt(1)) : "0");
        }
        // Active
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Unemployed WHERE status=?")) {
            ps.setString(1, "активний");
            ResultSet rs = ps.executeQuery();
            lblActive.setText(rs.next() ? String.valueOf(rs.getInt(1)) : "0");
        }
        // Employed
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Unemployed WHERE status=?")) {
            ps.setString(1, "працевлаштований");
            ResultSet rs = ps.executeQuery();
            lblEmployed.setText(rs.next() ? String.valueOf(rs.getInt(1)) : "0");
        }
        // Interview
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Unemployed WHERE status=?")) {
            ps.setString(1, "на співбесіді");
            ResultSet rs = ps.executeQuery();
            lblInterview.setText(rs.next() ? String.valueOf(rs.getInt(1)) : "0");
        }
        // Vacancies
        try (ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM Vacancies")) {
            lblVacancies.setText(rs.next() ? String.valueOf(rs.getInt(1)) : "0");
        }
        // Applications
        try (ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM Applications")) {
            lblApplications.setText(rs.next() ? String.valueOf(rs.getInt(1)) : "0");
        }
    }

    private void refreshStatusChart(Connection conn) throws SQLException {
        statusChartBox.getChildren().clear();

        Label title = new Label("📊  Розподіл за статусом");
        title.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 13px; -fx-font-weight: bold;");
        statusChartBox.getChildren().add(title);

        Map<String, String[]> statusColors = new LinkedHashMap<>();
        statusColors.put("активний",          new String[]{"#00b894", "Активні"});
        statusColors.put("на співбесіді",      new String[]{"#ffa502", "На співбесіді"});
        statusColors.put("працевлаштований",   new String[]{"#6c63ff", "Працевлаштовані"});

        int total = 0;
        try (ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM Unemployed")) {
            if (rs.next()) total = rs.getInt(1);
        }
        if (total == 0) {
            statusChartBox.getChildren().add(noDataLabel());
            return;
        }

        for (Map.Entry<String, String[]> e : statusColors.entrySet()) {
            String status = e.getKey();
            String color  = e.getValue()[0];
            String label  = e.getValue()[1];

            int count = 0;
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Unemployed WHERE status=?")) {
                ps.setString(1, status);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) count = rs.getInt(1);
            }
            double pct = total > 0 ? (double) count / total : 0;

            statusChartBox.getChildren().add(buildBarRow(label, count, pct, color));
        }
    }

    private void refreshSalaryChart(Connection conn) throws SQLException {
        salaryChartBox.getChildren().clear();

        Label title = new Label("💰  Топ-5 вакансій за зарплатою");
        title.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 13px; -fx-font-weight: bold;");
        salaryChartBox.getChildren().add(title);

        String sql = "SELECT job_title, employer_name, salary FROM Vacancies ORDER BY salary DESC LIMIT 5";
        try (ResultSet rs = conn.createStatement().executeQuery(sql)) {
            int maxSalary = 1;
            // first pass
            java.util.List<int[]> salaries = new java.util.ArrayList<>();
            java.util.List<String[]> names  = new java.util.ArrayList<>();
            ResultSet rs2 = conn.createStatement().executeQuery(sql);
            while (rs2.next()) {
                int s = rs2.getInt("salary");
                if (s > maxSalary) maxSalary = s;
                salaries.add(new int[]{s});
                names.add(new String[]{rs2.getString("job_title"), rs2.getString("employer_name")});
            }
            if (names.isEmpty()) {
                salaryChartBox.getChildren().add(noDataLabel());
                return;
            }
            String[] colors = {"#6c63ff", "#00b894", "#ffa502", "#ff4757", "#a55eea"};
            for (int i = 0; i < names.size(); i++) {
                String label = names.get(i)[0] + " · " + (names.get(i)[1] != null ? names.get(i)[1] : "");
                int salary   = salaries.get(i)[0];
                double pct   = (double) salary / maxSalary;
                salaryChartBox.getChildren().add(
                        buildBarRow(label, salary, pct, colors[i % colors.length], " грн")
                );
            }
        }
    }

    private Node buildBarRow(String labelText, int count, double pct, String color) {
        return buildBarRow(labelText, count, pct, color, "");
    }

    private Node buildBarRow(String labelText, int count, double pct, String color, String suffix) {
        Label name = new Label(labelText);
        name.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 11px;");
        name.setPrefWidth(180);
        name.setMinWidth(180);
        name.setMaxWidth(180);
        name.setWrapText(true);

        ProgressBar bar = new ProgressBar(pct);
        bar.setPrefHeight(14);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setStyle(
            "-fx-accent: " + color + ";" +
            "-fx-background-color: #252847;" +
            "-fx-background-radius: 7;" +
            "-fx-border-radius: 7;"
        );
        HBox.setHgrow(bar, Priority.ALWAYS);

        Label val = new Label(count + suffix);
        val.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 12px;");
        val.setPrefWidth(80);
        val.setAlignment(Pos.CENTER_RIGHT);

        HBox row = new HBox(10, name, bar, val);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Label noDataLabel() {
        Label l = new Label("Немає даних");
        l.setStyle("-fx-text-fill: #3a4070; -fx-font-style: italic;");
        return l;
    }
}
