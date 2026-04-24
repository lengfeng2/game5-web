package com.fishing;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.Random;

public class Fish {
    private double x, y;
    private double vx, vy;
    private FishType type;
    private int width, height;
    private boolean isAlive;
    private Random random;
    private int direction; // 1: right, -1: left
    private long lastDirectionChange;
    private long directionChangeInterval;

    public Fish(FishType type, int panelWidth, int panelHeight) {
        this.type = type;
        this.width = type.getWidth();
        this.height = type.getHeight();
        this.isAlive = true;
        this.random = new Random();
        this.lastDirectionChange = System.currentTimeMillis();
        this.directionChangeInterval = 1000 + random.nextInt(2000);

        // 随机初始位置（从屏幕两侧出现）
        if (random.nextBoolean()) {
            this.x = -width;
            this.direction = 1;
        } else {
            this.x = panelWidth;
            this.direction = -1;
        }
        // 随机Y位置（在水面以下）
        this.y = 150 + random.nextDouble() * (panelHeight - 200);

        // 初始速度
        updateVelocity();
    }

    private void updateVelocity() {
        double baseSpeed = type.getSpeed();
        this.vx = direction * (baseSpeed + random.nextDouble() * 0.5);
        this.vy = (random.nextDouble() - 0.5) * 0.8;
    }

    public void update(int panelWidth, int panelHeight) {
        if (!isAlive) return;

        // 更新位置
        x += vx;
        y += vy;

        // 随机改变方向
        long now = System.currentTimeMillis();
        if (now - lastDirectionChange > directionChangeInterval) {
            lastDirectionChange = now;
            directionChangeInterval = 1000 + random.nextInt(2000);
            
            // 有一定概率改变水平方向
            if (random.nextDouble() < 0.3) {
                direction *= -1;
            }
            updateVelocity();
        }

        // 边界检查（Y方向）
        if (y < 150) {
            y = 150;
            vy = Math.abs(vy);
        }
        if (y > panelHeight - 50) {
            y = panelHeight - 50;
            vy = -Math.abs(vy);
        }

        // 检查是否超出屏幕（X方向）
        if (x < -width - 50 || x > panelWidth + 50) {
            isAlive = false;
        }
    }

    public void draw(Graphics2D g2d) {
        if (!isAlive) return;

        g2d.setColor(type.getColor());
        
        // 保存当前变换
        AffineTransform oldTransform = g2d.getTransform();
        
        // 如果鱼向左游，翻转绘制
        if (direction == -1) {
            g2d.translate(x + width, y);
            g2d.scale(-1, 1);
            g2d.translate(-x, -y);
        }

        // 绘制鱼身体（椭圆形）
        g2d.fillOval((int) x, (int) (y + height * 0.25), width, height / 2);

        // 绘制鱼头
        g2d.fillOval((int) (x + width * 0.7), (int) (y + height * 0.1), (int) (width * 0.4), (int) (height * 0.8));

        // 绘制鱼尾巴
        int[] tailX = {(int) (x - width * 0.2), (int) x, (int) x};
        int[] tailY = {(int) (y + height * 0.5), (int) (y + height * 0.2), (int) (y + height * 0.8)};
        g2d.fillPolygon(tailX, tailY, 3);

        // 绘制鱼鳍
        int[] finX = {(int) (x + width * 0.4), (int) (x + width * 0.6), (int) (x + width * 0.5)};
        int[] finY = {(int) (y + height * 0.25), (int) (y + height * 0.25), (int) y};
        g2d.fillPolygon(finX, finY, 3);

        // 绘制眼睛
        g2d.setColor(Color.WHITE);
        g2d.fillOval((int) (x + width * 0.85), (int) (y + height * 0.35), 5, 5);
        g2d.setColor(Color.BLACK);
        g2d.fillOval((int) (x + width * 0.87), (int) (y + height * 0.37), 3, 3);

        // 如果是稀有鱼，添加特殊效果
        if (type.isRare()) {
            g2d.setColor(new Color(255, 215, 0, 100));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval((int) x - 3, (int) y - 3, width + 6, height + 6);
        }

        // 恢复变换
        g2d.setTransform(oldTransform);
    }

    public boolean isAlive() {
        return isAlive;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }

    public FishType getType() {
        return type;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}