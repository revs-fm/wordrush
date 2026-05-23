package com.wordrush;

import com.wordrush.util.DatabaseConnection;
import com.wordrush.util.EnvConfig;
import com.wordrush.util.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Load .env before anything touches the DB
        EnvConfig.load();

        primaryStage.setTitle("Word Rush");
        primaryStage.setResizable(false);

        SceneManager.setPrimaryStage(primaryStage);
        SceneManager.switchTo(SceneManager.LOGIN_SCREEN);
    }

    @Override
    public void stop() {
        // Clean up DB connection on app close
        DatabaseConnection.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
