package com.wordrush.util;

import com.wordrush.model.Player;

/**
 * Simple singleton that holds the currently logged-in player.
 * Avoids passing the Player object through every controller manually.
 */
public class SessionManager {

    private static Player currentPlayer = null;

    public static void setCurrentPlayer(Player player) {
        currentPlayer = player;
    }

    public static Player getCurrentPlayer() {
        return currentPlayer;
    }

    public static void clearSession() {
        currentPlayer = null;
    }

    public static boolean isLoggedIn() {
        return currentPlayer != null;
    }
}
