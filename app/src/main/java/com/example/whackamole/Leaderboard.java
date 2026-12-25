package com.example.whackamole;

import java.util.ArrayList;

/**
 * Stores the five highest-scoring players for the current app session.
 */
public class Leaderboard {

    private static Leaderboard leaderboardInstance;
    private static final int MAX_LEADERBOARD_SIZE = 5;

    private final ArrayList<Player> leaderboard;

    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    public static Leaderboard getInstance() {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
        }
        return leaderboardInstance;
    }

    /**
     * Adds a player, sorts by score from highest to lowest, and keeps only the top five.
     */
    public void updateLeaderboard(Player newPlayer) {
        if (newPlayer == null) {
            return;
        }

        leaderboard.add(newPlayer);
        leaderboard.sort((first, second) ->
                Integer.compare(second.getPlayerScore(), first.getPlayerScore()));

        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    public ArrayList<Player> getLeaderboard() {
        return new ArrayList<>(leaderboard);
    }
}