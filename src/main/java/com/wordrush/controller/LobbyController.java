package com.wordrush.controller;

import com.wordrush.util.PlayerDAO;
import com.wordrush.util.SceneManager;
import com.wordrush.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class LobbyController implements Initializable {

    @FXML private Label          welcomeLabel;
    @FXML private Label          bestWpmLabel;
    @FXML private ToggleGroup    difficultyGroup;
    @FXML private RadioButton    easyRadio;
    @FXML private RadioButton    mediumRadio;
    @FXML private RadioButton    hardRadio;
    @FXML private Label          difficultyDesc;

    // Descriptions shown per difficulty
    private static final String EASY_DESC   = "Short words · Slow speed · 3 words max on screen";
    private static final String MEDIUM_DESC = "Medium words · Normal speed · 5 words max on screen";
    private static final String HARD_DESC   = "Long words · Fast speed · 8 words max on screen";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        String username = SessionManager.getCurrentPlayer().getUsername();
        welcomeLabel.setText("Welcome back, " + username + "!");

        // Load personal best from DB
        try {
            int best = PlayerDAO.getPersonalBestWpm(SessionManager.getCurrentPlayer().getId());
            bestWpmLabel.setText(best > 0 ? "Your best: " + best + " WPM" : "No games played yet.");
        } catch (SQLException e) {
            bestWpmLabel.setText("Could not load best score.");
        }

        // Update description when difficulty changes
        difficultyGroup.selectedToggleProperty().addListener((obs, old, now) -> updateDesc());
        easyRadio.setSelected(true);
        updateDesc();
    }

    private void updateDesc() {
        RadioButton selected = (RadioButton) difficultyGroup.getSelectedToggle();
        if (selected == null) return;
        difficultyDesc.setText(switch (selected.getText()) {
            case "Medium" -> MEDIUM_DESC;
            case "Hard"   -> HARD_DESC;
            default       -> EASY_DESC;
        });
    }

    @FXML
    private void handlePlay() {
        RadioButton selected = (RadioButton) difficultyGroup.getSelectedToggle();
        String difficulty = selected != null ? selected.getText() : "Easy";

        // Pass difficulty to the GameController via a simple static field
        GameController.selectedDifficulty = difficulty;
        SceneManager.switchTo(SceneManager.GAME_SCREEN);
    }

    @FXML
    private void handleHistory() {
        SceneManager.switchTo(SceneManager.HISTORY_SCREEN);
    }

    @FXML
    private void handleLogout() {
        SessionManager.clearSession();
        SceneManager.switchTo(SceneManager.LOGIN_SCREEN);
    }
}
