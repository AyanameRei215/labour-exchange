package com.labourexchange;

import com.labourexchange.dao.DatabaseManager;
import com.labourexchange.view.ApplicationTab;
import com.labourexchange.view.DashboardTab;
import com.labourexchange.view.UnemployedTab;
import com.labourexchange.view.VacancyTab;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Точка входу JavaFX-додатку «Біржа праці».
 * Архітектура: MVC + DAO + Singleton (DatabaseManager).
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseManager.getInstance(); // Singleton init

        BorderPane root = new BorderPane();
        root.setCenter(buildTabPane());

        Scene scene = new Scene(root, 1280, 780);
        String css = getClass().getResource("/com/labourexchange/css/styles.css").toExternalForm();
        scene.getStylesheets().add(css);

        primaryStage.setTitle("Біржа праці");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(640);
        primaryStage.show();
    }

    private HBox buildHeader() {
        // Logo / icon area
        Label icon = new Label("⚡");
        icon.setFont(Font.font("System", FontWeight.BOLD, 22));
        icon.setTextFill(Color.web("#6c63ff"));

        Label title = new Label("Біржа праці");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label("Система обліку безробітних · КПІ ім. Ігоря Сікорського");
        subtitle.setStyle("-fx-text-fill: #4a5580; -fx-font-size: 11px;");

        VBox titleBox = new VBox(2, title, subtitle);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        HBox left = new HBox(12, icon, titleBox);
        left.setAlignment(Pos.CENTER_LEFT);

        Label version = new Label("v1.0.0  |  Java 17 + JavaFX 21 + SQLite");
        version.setStyle("-fx-text-fill: #3a4070; -fx-font-size: 11px;");

        HBox header = new HBox(left);
        HBox.setHgrow(left, Priority.ALWAYS);
        header.getChildren().add(version);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("app-header");
        return header;
    }

    private TabPane buildTabPane() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        DashboardTab dashboardTab = new DashboardTab();
        UnemployedTab unemployedTab = new UnemployedTab();
        VacancyTab vacancyTab = new VacancyTab();
        ApplicationTab appTab = new ApplicationTab();

        Tab tDash = new Tab("  📊  Дашборд  ", dashboardTab.getContent());
        Tab tUnem = new Tab("  👤  Безробітні  ", unemployedTab.getContent());
        Tab tVac  = new Tab("  💼  Вакансії  ",   vacancyTab.getContent());
        Tab tApp  = new Tab("  📋  Заявки  ",      appTab.getContent());

        tabPane.getTabs().addAll(tDash, tUnem, tVac, tApp);

        // Refresh dashboard when switching to it
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, old, now) -> {
            if (now == tDash) dashboardTab.refresh();
        });

        return tabPane;
    }

    @Override
    public void stop() {
        DatabaseManager.getInstance().close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
