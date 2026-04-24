package com.fishing;

import java.awt.Color;

public enum ItemType {
    TIME_EXTEND("时间延长", 10, "+5秒时间", Color.GREEN),
    SCORE_DOUBLE("双倍分数", 8, "接下来30秒分数翻倍", Color.YELLOW),
    HOOK_ENLARGE("鱼钩扩大", 15, "鱼钩范围扩大50%", Color.BLUE),
    FISH_MAGNET("磁铁", 5, "吸引附近的鱼", Color.MAGENTA);

    private final String name;
    private final int spawnRate;
    private final String description;
    private final Color color;

    ItemType(String name, int spawnRate, String description, Color color) {
        this.name = name;
        this.spawnRate = spawnRate;
        this.description = description;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public int getSpawnRate() {
        return spawnRate;
    }

    public String getDescription() {
        return description;
    }

    public Color getColor() {
        return color;
    }
}