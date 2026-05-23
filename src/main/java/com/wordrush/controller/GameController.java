package com.wordrush.controller;

import com.wordrush.model.FallingWord;
import com.wordrush.util.MatchHistoryDAO;
import com.wordrush.util.SceneManager;
import com.wordrush.util.SessionManager;
import com.wordrush.util.WordBank;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.ResourceBundle;

public class GameController implements Initializable {

    public static String selectedDifficulty = "Easy";

    @FXML private Pane       gamePane;
    @FXML private TextField  inputField;
    @FXML private Label      wpmLabel;
    @FXML private Label      scoreLabel;
    @FXML private Label      livesLabel;
    @FXML private Label      accuracyLabel;
    @FXML private Label      difficultyLabel;
    @FXML private Label      timerLabel;
    @FXML private Button     submitButton;

    private final List<FallingWord> activeWords = new ArrayList<>();
    private final List<FallingWord> toRemove    = new ArrayList<>();
    private AnimationTimer          animTimer;
    private final Random            rng         = new Random();

    private int     lives             = 5;
    private int     score             = 0;
    private int     wordsDestroyed    = 0;
    private int     wordsMissed       = 0;
    private int     totalKeystrokes   = 0;
    private int     correctKeystrokes = 0;
    private long    gameStartNano;
    private int     frameCount        = 0;
    private boolean gameOver          = false;

    private static final int GAME_DURATION_SECONDS = 60;
    private int secondsRemaining = GAME_DURATION_SECONDS;
    private long lastSecondNano  = 0;

    private double canvasWidth;
    private double canvasHeight;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        difficultyLabel.setText("Difficulty: " + selectedDifficulty);
        timerLabel.setText("Time: 60");
        submitButton.setDisable(true);
        updateHud();

        gamePane.sceneProperty().addListener((obs, old, scene) -> {
            if (scene != null) {
                gamePane.layout();
                canvasWidth  = gamePane.getWidth()  > 0 ? gamePane.getWidth()  : 700;
                canvasHeight = gamePane.getHeight() > 0 ? gamePane.getHeight() : 450;
                drawDangerLine();
            }
        });

        inputField.textProperty().addListener((obs, old, text) -> {
            if (!old.isEmpty() && text.length() > old.length()) {
                totalKeystrokes++;
            }
        });

        inputField.setOnAction(e -> checkWord());

        gameStartNano  = System.nanoTime();
        lastSecondNano = gameStartNano;
        startGameLoop();
    }

    private void drawDangerLine() {
        Line dangerLine = new Line(0, canvasHeight - 2, canvasWidth, canvasHeight - 2);
        dangerLine.setStroke(Color.RED);
        dangerLine.setStrokeWidth(2);
        dangerLine.getStrokeDashArray().addAll(10.0, 5.0);
        gamePane.getChildren().add(dangerLine);
    }

    private void startGameLoop() {
        animTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (gameOver) return;

                frameCount++;

                // Countdown timer
                if (now - lastSecondNano >= 1_000_000_000L) {
                    lastSecondNano = now;
                    secondsRemaining--;
                    timerLabel.setText("Time: " + secondsRemaining);
                    if (secondsRemaining <= 0) {
                        triggerGameOver("Time's up!");
                        return;
                    }
                }

                // Spawn words
                int spawnInterval = WordBank.getSpawnInterval(selectedDifficulty);
                if (frameCount % spawnInterval == 0
                        && activeWords.size() < WordBank.getMaxWords(selectedDifficulty)) {
                    spawnWord();
                }

                // Move words down
                for (FallingWord fw : activeWords) {
                    fw.descend();
                    if (fw.isPastBottom(canvasHeight)) {
                        fw.markMissed();
                        toRemove.add(fw);
                        wordsMissed++;
                        lives--;
                        updateHud();
                        if (lives <= 0) {
                            triggerGameOver("No lives left!");
                            return;
                        }
                    }
                }

                for (FallingWord fw : toRemove) {
                    gamePane.getChildren().remove(fw.getTextNode());
                    activeWords.remove(fw);
                }
                toRemove.clear();

                if (frameCount % 60 == 0) refreshWpm(now);
            }
        };
        animTimer.start();
    }

    private void spawnWord() {
        if (canvasWidth == 0) canvasWidth = gamePane.getWidth();
        if (canvasWidth == 0) canvasWidth = 700;

        String word  = WordBank.getRandom(selectedDifficulty);
        double speed = WordBank.getSpeed(selectedDifficulty);
        double x     = 20 + rng.nextDouble() * (canvasWidth - 120);

        FallingWord fw = new FallingWord(word, x, speed);
        activeWords.add(fw);
        gamePane.getChildren().add(fw.getTextNode());
    }

    @FXML
    private void checkWord() {
        String typed = inputField.getText().trim();
        if (typed.isEmpty()) return;
        inputField.clear();

        boolean matched = false;
        for (FallingWord fw : activeWords) {
            if (fw.getWord().equalsIgnoreCase(typed)) {
                fw.markMatched();
                toRemove.add(fw);
                int multiplier = switch (selectedDifficulty) {
                    case "Hard"   -> 3;
                    case "Medium" -> 2;
                    default       -> 1;
                };
                score += (fw.getWord().length() * multiplier);
                wordsDestroyed++;
                correctKeystrokes += typed.length();
                updateHud();
                matched = true;
                break;
            }
        }

        if (!matched) {
            inputField.setStyle("-fx-border-color: #ff4444;");
            new Thread(() -> {
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                javafx.application.Platform.runLater(() -> inputField.setStyle(""));
            }).start();
        }

        totalKeystrokes += typed.length();
    }

    private void refreshWpm(long nowNano) {
        double elapsedMin = (nowNano - gameStartNano) / 60_000_000_000.0;
        int wpm = elapsedMin > 0 ? (int) (wordsDestroyed / elapsedMin) : 0;
        wpmLabel.setText("WPM: " + wpm);
    }

    private void updateHud() {
        scoreLabel.setText("Score: " + score);
        livesLabel.setText("Lives: " + lives);
        double acc = totalKeystrokes > 0
                ? (correctKeystrokes * 100.0 / totalKeystrokes)
                : 100.0;
        accuracyLabel.setText(String.format("Accuracy: %.1f%%", acc));
    }

    private void triggerGameOver(String reason) {
        gameOver = true;
        animTimer.stop();
        inputField.setDisable(true);
        submitButton.setDisable(false);

        Label overLabel = new Label("GAME OVER — " + reason);
        overLabel.setStyle("-fx-font-size: 36px; -fx-text-fill: #ff4444; -fx-font-weight: bold;");
        overLabel.setLayoutX(40);
        overLabel.setLayoutY(canvasHeight / 2 - 40);
        gamePane.getChildren().add(overLabel);
    }

    @FXML
    private void handleSubmitScore() {
        double elapsedMin = (GAME_DURATION_SECONDS - secondsRemaining) / 60.0;
        int finalWpm = elapsedMin > 0 ? (int) (wordsDestroyed / elapsedMin) : 0;
        double accuracy = totalKeystrokes > 0
                ? (correctKeystrokes * 100.0 / totalKeystrokes)
                : 100.0;

        try {
            MatchHistoryDAO.saveMatch(
                    SessionManager.getCurrentPlayer().getId(),
                    finalWpm,
                    accuracy,
                    selectedDifficulty,
                    wordsDestroyed,
                    wordsMissed,
                    score
            );
        } catch (SQLException e) {
            System.err.println("Failed to save score: " + e.getMessage());
        }

        SceneManager.switchTo(SceneManager.LOBBY_SCREEN);
    }

    @FXML
    private void handleQuit() {
        if (animTimer != null) animTimer.stop();
        SceneManager.switchTo(SceneManager.LOBBY_SCREEN);
    }
}