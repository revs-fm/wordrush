package com.wordrush.model;

import javafx.scene.text.Text;

/**
 * Represents a single word currently falling on the game canvas.
 * Holds both the data (the word string, position, speed) and
 * the JavaFX Text node that renders it.
 */
public class FallingWord {

    private final String word;
    private double x;
    private double y;
    private final double speed;   // pixels per animation frame
    private final Text  textNode; // the visual label on the canvas

    public FallingWord(String word, double x, double speed) {
        this.word     = word;
        this.x        = x;
        this.y        = 0;
        this.speed    = speed;
        this.textNode = new Text(word);
        this.textNode.setStyle("-fx-font-size: 18px; -fx-fill: #2a2a2a; -fx-font-weight: bold;");
        this.textNode.setX(x);
        this.textNode.setY(y);
    }

    /** Move the word down by its speed. Updates the Text node position too. */
    public void descend() {
        y += speed;
        textNode.setY(y);
    }

    /** Highlight the word as "matched" briefly before removal. */
    public void markMatched() {
        textNode.setStyle("-fx-font-size: 18px; -fx-fill: #00ff88; -fx-font-weight: bold;");
    }

    /** Highlight the word red when it hits the bottom. */
    public void markMissed() {
        textNode.setStyle("-fx-font-size: 18px; -fx-fill: #ff4444; -fx-font-weight: bold;");
    }

    public String getWord()    { return word; }
    public double getX()       { return x; }
    public double getY()       { return y; }
    public Text   getTextNode(){ return textNode; }

    /** Returns true if this word has fallen past the given bottom boundary. */
    public boolean isPastBottom(double canvasHeight) {
        return y >= canvasHeight;
    }
}
