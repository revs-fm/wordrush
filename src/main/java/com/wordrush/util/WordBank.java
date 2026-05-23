package com.wordrush.util;

import java.util.List;
import java.util.Random;

/**
 * Static word lists for each difficulty tier.
 * Easy: short common words. Medium: longer words. Hard: tricky long words.
 */
public class WordBank {

    private static final Random RNG = new Random();

    private static final List<String> EASY = List.of(
        "cat", "dog", "run", "sit", "box", "top", "hit", "hop",
        "sky", "fly", "cup", "sun", "log", "big", "map", "bus",
        "hat", "red", "win", "key", "lip", "arm", "leg", "eye",
        "ear", "toe", "ant", "bee", "mud", "fan"
    );

    private static final List<String> MEDIUM = List.of(
        "apple", "brave", "clock", "dance", "eagle", "flame",
        "grape", "house", "ivory", "joker", "knife", "lemon",
        "mango", "night", "ocean", "piano", "queen", "river",
        "snake", "tower", "umbra", "vivid", "water", "xenon",
        "yacht", "zebra", "storm", "brush", "crisp", "dwarf",
        "excel", "frost", "globe", "happy", "input", "jumpy"
    );

    private static final List<String> HARD = List.of(
        "abstract", "alchemy", "baroque", "catalyst", "diligent",
        "eloquent", "fragment", "graceful", "heritage", "infinite",
        "judgment", "knightly", "labyrinth", "manifest", "nautical",
        "obsolete", "parallel", "quotient", "rhetoric", "stagnant",
        "temporal", "ultimate", "vigorous", "wanderer", "xenolith",
        "yearning", "zeppelin", "aberrant", "blackout", "cascades",
        "declared", "emphasis", "flickers", "granular", "hostname"
    );

    public static String getRandom(String difficulty) {
        return switch (difficulty.toLowerCase()) {
            case "hard"   -> HARD.get(RNG.nextInt(HARD.size()));
            case "medium" -> MEDIUM.get(RNG.nextInt(MEDIUM.size()));
            default       -> EASY.get(RNG.nextInt(EASY.size()));
        };
    }

    /** Word fall speed in pixels per frame, by difficulty. */
    public static double getSpeed(String difficulty) {
        return switch (difficulty.toLowerCase()) {
            case "hard"   -> 1.8;
            case "medium" -> 1.2;
            default       -> 0.7;
        };
    }

    /** Max simultaneous words on screen, by difficulty. */
    public static int getMaxWords(String difficulty) {
        return switch (difficulty.toLowerCase()) {
            case "hard"   -> 8;
            case "medium" -> 5;
            default       -> 3;
        };
    }

    /** How many frames between new word spawns (lower = more frequent). */
    public static int getSpawnInterval(String difficulty) {
        return switch (difficulty.toLowerCase()) {
            case "hard"   -> 90;
            case "medium" -> 130;
            default       -> 180;
        };
    }
}
