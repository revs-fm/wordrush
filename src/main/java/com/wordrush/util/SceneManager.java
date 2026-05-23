package com.wordrush.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Central scene switcher. All screen transitions go through here.
 * Add a new screen by adding a constant and a method below.
 */
public class SceneManager {

    private static Stage primaryStage;

    public static final String LOGIN_SCREEN   = "/com/wordrush/login.fxml";
    public static final String LOBBY_SCREEN   = "/com/wordrush/lobby.fxml";
    public static final String GAME_SCREEN    = "/com/wordrush/game.fxml";
    public static final String HISTORY_SCREEN = "/com/wordrush/history.fxml";

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Switches the current scene. Returns the controller for that scene
     * so the caller can pass data to it if needed.
     */
    public static <T> T switchTo(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.show();
            return loader.getController();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load scene: " + fxmlPath, e);
        }
    }
}
