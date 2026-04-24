package com.fishing;

import java.awt.*;
import java.util.Random;

public class Item {
    private double x, y;
    private double vy;
    private ItemType type;
    private int size;
    private boolean isActive;
    private Random random;
    private long spawnTime;
    private static final long LIFE_TIME = 8000; // 8秒后消失

    public Item(ItemType type, int panelWidth) {
        this.type = type;
        this.size = 25;
        this.isActive = true;
        this.random = new Random();
        this.spawnTime = System.currentTimeMillis();

        // 随机X位置
        this.x = 50 + random.nextDouble() * (panelWidth - 100);
        // 从顶部开始下落
        this.y = -size;
        // 下落速度
        this.vy = 1.5 + random.nextDouble() * 1.0;
    }

    public void update(int panelHeight) {
        if (!isActive) return;

        // 更新位置
        y += vy;

        // 检查是否超出屏幕底部
        if (y > panelHeight + 50) {
            isActive = false;
        }

        // 检查是否超时
        if (System.currentTimeMillis() - spawnTime > LIFE_TIME) {
            isActive = false;
        }
    }

    public void draw(Graphics2D g2d) {
        if (!isActive) return;

        // 绘制闪烁效果
        long elapsed = System.currentTimeMillis() - spawnTime;
        double alpha = 0.7 + 0.3 * Math.sin(elapsed * 0.01);
        
        g2d.setColor(new Color(
            type.getColor().getRed(),
            type.getColor().getGreen(),
            type.getColor().getBlue(),
            (int) (alpha * 255)
        ));

        // 绘制道具（星形）
        int[] xPoints = new int[10];
        int[] yPoints = new int[10];
        
        for (int i = 0; i < 10; i++) {
            double angle = i * Math.PI / 5 - Math.PI / 2;
            int r = (i % 2 == 0) ? size / 2 : size / 4;
            xPoints[i] = (int) (x + r * Math.cos(angle));
            yPoints[i] = (int) (y + r * Math.sin(angle));
        }
        
        g2d.fillPolygon(xPoints, yPoints, 10);

        // 绘制边框
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawPolygon(xPoints, yPoints, 10);

        // 绘制道具类型标识（首字母）
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        String initial = type.getName().substring(0, 1);
        FontMetrics fm = g2d.getFontMetrics();
        int textX = (int) x - fm.stringWidth(initial) / 2;
        int textY = (int) y + fm.getAscent() / 2 - 2;
        g2d.drawString(initial, textX, textY);
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public ItemType getType() {
        return type;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) (x - size / 2), (int) (y - size / 2), size, size);
    }
}