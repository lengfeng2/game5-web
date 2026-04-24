package com.fishing;

import java.awt.Color;

public enum FishType {
    SMALL_FISH("小鱼", 10, 3, 0.3, Color.GREEN, 15, 10),
    MEDIUM_FISH("中型鱼", 25, 2, 0.2, Color.BLUE, 25, 15),
    LARGE_FISH("大鱼", 50, 1.5, 0.15, Color.ORANGE, 35, 20),
    RARE_FISH1("金鳞鱼", 100, 1.2, 0.08, Color.YELLOW, 30, 18),
    RARE_FISH2("彩虹鱼", 150, 1.0, 0.05, Color.MAGENTA, 28, 16),
    RARE_FISH3("月光鱼", 200, 0.8, 0.03, Color.CYAN, 32, 17),
    LEGENDARY_FISH("传说鱼王", 500, 0.6, 0.01, new Color(255, 215, 0), 45, 25);

    private final String name;
    private final int score;
    private final double speed;
    private final double spawnRate;
    private final Color color;
    private final int width;
    private final int height;
    private final boolean isRare;

    FishType(String name, int score, double speed, double spawnRate, Color color, int width, int height) {
        this.name = name;
        this.score = score;
        this.speed = speed;
        this.spawnRate = spawnRate;
        this.color = color;
        this.width = width;
        this.height = height;
        this.isRare = score >= 100;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public double getSpeed() {
        return speed;
    }

    public double getSpawnRate() {
        return spawnRate;
    }

    public Color getColor() {
        return color;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isRare() {
        return isRare;
    }
}