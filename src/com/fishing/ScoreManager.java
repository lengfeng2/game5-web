package com.fishing;

import java.io.*;
import java.nio.file.*;

public class ScoreManager {
    private static final String SCORE_FILE = "highscore.dat";
    private int highScore;

    public ScoreManager() {
        loadHighScore();
    }

    private void loadHighScore() {
        try {
            Path path = Paths.get(SCORE_FILE);
            if (Files.exists(path)) {
                BufferedReader reader = Files.newBufferedReader(path);
                String line = reader.readLine();
                if (line != null && !line.isEmpty()) {
                    highScore = Integer.parseInt(line);
                } else {
                    highScore = 0;
                }
                reader.close();
            } else {
                highScore = 0;
            }
        } catch (Exception e) {
            highScore = 0;
            e.printStackTrace();
        }
    }

    public void saveHighScore(int score) {
        if (score > highScore) {
            highScore = score;
            try {
                BufferedWriter writer = Files.newBufferedWriter(Paths.get(SCORE_FILE));
                writer.write(String.valueOf(highScore));
                writer.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public int getHighScore() {
        return highScore;
    }

    public boolean isNewHighScore(int score) {
        return score > highScore;
    }
}