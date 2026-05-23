package com.wordrush.model;

import javafx.beans.property.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents one completed game session.
 * Uses JavaFX properties so it works directly in a TableView.
 */
public class MatchHistory {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final IntegerProperty id             = new SimpleIntegerProperty();
    private final IntegerProperty wpm            = new SimpleIntegerProperty();
    private final DoubleProperty  accuracy       = new SimpleDoubleProperty();
    private final StringProperty  difficulty     = new SimpleStringProperty();
    private final IntegerProperty wordsDestroyed = new SimpleIntegerProperty();
    private final IntegerProperty wordsMissed    = new SimpleIntegerProperty();
    private final IntegerProperty score          = new SimpleIntegerProperty();
    private final StringProperty  playedAt       = new SimpleStringProperty();

    private LocalDateTime playedAtRaw; // kept for the LineChart

    public MatchHistory() {}

    public MatchHistory(int id, int wpm, double accuracy, String difficulty,
                        int wordsDestroyed, int wordsMissed, int score,
                        LocalDateTime playedAt) {
        this.id.set(id);
        this.wpm.set(wpm);
        this.accuracy.set(accuracy);
        this.difficulty.set(difficulty);
        this.wordsDestroyed.set(wordsDestroyed);
        this.wordsMissed.set(wordsMissed);
        this.score.set(score);
        this.playedAtRaw = playedAt;
        this.playedAt.set(playedAt != null ? playedAt.format(FMT) : "");
    }

    // Property getters (needed by TableView)
    public IntegerProperty idProperty()             { return id; }
    public IntegerProperty wpmProperty()            { return wpm; }
    public DoubleProperty  accuracyProperty()       { return accuracy; }
    public StringProperty  difficultyProperty()     { return difficulty; }
    public IntegerProperty wordsDestroyedProperty() { return wordsDestroyed; }
    public IntegerProperty wordsMissedProperty()    { return wordsMissed; }
    public IntegerProperty scoreProperty()          { return score; }
    public StringProperty  playedAtProperty()       { return playedAt; }

    // Plain getters
    public int    getId()             { return id.get(); }
    public int    getWpm()            { return wpm.get(); }
    public double getAccuracy()       { return accuracy.get(); }
    public String getDifficulty()     { return difficulty.get(); }
    public int    getWordsDestroyed() { return wordsDestroyed.get(); }
    public int    getWordsMissed()    { return wordsMissed.get(); }
    public int    getScore()          { return score.get(); }
    public String getPlayedAt()       { return playedAt.get(); }
    public LocalDateTime getPlayedAtRaw() { return playedAtRaw; }
}
