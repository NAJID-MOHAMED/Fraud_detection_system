package com.frauddetection;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FraudDetectionUI extends Application {

    private static FraudDetectionUI instance;
    private FraudDetectionManager manager;
    private MainView mainView;
    private GestionRule gestionRule;
    private Label dateLabel;

    public FraudDetectionUI() {
        instance = this;
        this.gestionRule = new GestionRule();
    }

    public static FraudDetectionUI getInstance() {
        return instance;
    }

    @Override
    public void start(Stage stage) {
        manager = new FraudDetectionManager();
        mainView = new MainView(manager);

        // Date label
        dateLabel = new Label();
        dateLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #FFFFFF;");
        updateDate();

        // Update date periodically
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> updateDate())
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        // Buttons
        Button startButton = new Button("Start");
        Button stopButton = new Button("Stop");
        configureButtons(startButton, stopButton);

        // Top bar
        HBox topBar = new HBox(10, dateLabel, startButton, stopButton);
        topBar.setPrefHeight(80);
        topBar.setStyle("-fx-background-color: #007BFF; -fx-alignment: center-left; -fx-padding: 10px;");

        // TabPane
        StatisticsView statisticsView = new StatisticsView(mainView);
        TabPane tabPane = createTabPane(statisticsView, new RuleManagementView(gestionRule));

        // Root layout
        VBox root = new VBox(topBar, tabPane);
        Scene scene = new Scene(root, 1200, 800);

        // Stage setup
        stage.setScene(scene);
        stage.setTitle("Fraud Detection System");
        stage.show();

        // Start statistics updater
        statisticsView.startStatisticsUpdater();
    }

    private void configureButtons(Button startButton, Button stopButton) {
        startButton.setStyle("-fx-background-color: #28A745; -fx-text-fill: white; -fx-font-size: 14px;");
        stopButton.setStyle("-fx-background-color: #DC3545; -fx-text-fill: white; -fx-font-size: 14px;");

        startButton.setOnAction(e -> {
            System.out.println("Start button clicked");
            manager.startTransactionGenerator();
        });

        stopButton.setOnAction(e -> {
            System.out.println("Stop button clicked");
            manager.stopTransactionGenerator();
        });
    }

    private void updateDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        dateLabel.setText("Current Date: " + LocalDateTime.now().format(formatter));
    }

    private TabPane createTabPane(StatisticsView statisticsView, RuleManagementView ruleManagementView) {
        TabPane tabPane = new TabPane();

        Tab mainTab = new Tab("Transactions & Alerts", mainView.getView());
        Tab statisticsTab = new Tab("Statistics", statisticsView.getView());
        Tab ruleManagementTab = new Tab("Rule Management", ruleManagementView.getView());
        Tab historyTab = new Tab("Historical events", HistoricalView.getView());

        setTabIcon(mainTab, "/images/home.png");
        setTabIcon(statisticsTab, "/images/statistics.png");
        setTabIcon(ruleManagementTab, "/images/rules.png");
        setTabIcon(historyTab, "/images/historique.png");

        tabPane.getTabs().addAll(mainTab, statisticsTab, ruleManagementTab, historyTab);
        tabPane.setStyle("-fx-tab-min-width: 300px; -fx-tab-height: 50px; -fx-background-color: #F9F9F9;");
        return tabPane;
    }

    private void setTabIcon(Tab tab, String iconPath) {
        Image iconImage = new Image(getClass().getResourceAsStream(iconPath));
        ImageView iconView = new ImageView(iconImage);
        iconView.setFitHeight(30);
        iconView.setFitWidth(30);
        tab.setGraphic(iconView);
    }

    public static void main(String[] args) {
        launch(args);
    }

    public MainView getMainView() {
        return mainView; // Retourner l'instance de MainView
    }
}
