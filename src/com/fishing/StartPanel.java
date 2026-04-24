package com.fishing;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StartPanel extends JPanel implements ActionListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int WATER_HEIGHT = 450;

    private FishingGame game;
    private Timer timer;
    private int waveOffset;
    private JButton startButton;
    private JButton collectionButton;
    private JLabel highScoreLabel;
    private JLabel titleLabel;

    public StartPanel(FishingGame game) {
        this.game = game;
        this.waveOffset = 0;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setLayout(null);
        setBackground(new Color(135, 206, 235));

        // 创建UI组件
        createUIComponents();

        // 创建动画计时器
        timer = new Timer(50, this);
        timer.start();
    }

    private void createUIComponents() {
        // 标题
        titleLabel = new JLabel("海边钓鱼");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 48));
        titleLabel.setForeground(new Color(25, 118, 210));
        titleLabel.setBounds(WIDTH / 2 - 120, 50, 300, 60);
        add(titleLabel);

        // 最高分显示
        int highScore = game.getScoreManager().getHighScore();
        highScoreLabel = new JLabel("最高分: " + highScore);
        highScoreLabel.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        highScoreLabel.setForeground(Color.WHITE);
        highScoreLabel.setBounds(WIDTH / 2 - 60, 120, 150, 30);
        add(highScoreLabel);

        // 开始按钮
        startButton = new JButton("开始游戏");
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 24));
        startButton.setBounds(WIDTH / 2 - 100, 400, 200, 50);
        startButton.setBackground(new Color(76, 175, 80));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> {
            game.setGameState(GameState.PLAYING);
        });
        add(startButton);

        // 图鉴按钮
        collectionButton = new JButton("鱼图鉴");
        collectionButton.setFont(new Font("微软雅黑", Font.BOLD, 18));
        collectionButton.setBounds(WIDTH / 2 - 100, 470, 200, 40);
        collectionButton.setBackground(new Color(33, 150, 243));
        collectionButton.setForeground(Color.WHITE);
        collectionButton.setFocusPainted(false);
        collectionButton.addActionListener(e -> {
            game.setGameState(GameState.COLLECTION);
        });
        add(collectionButton);

        // 游戏说明
        JLabel instructionLabel = new JLabel("操作说明: 点击屏幕投放鱼钩，再次点击收杆");
        instructionLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        instructionLabel.setForeground(new Color(66, 66, 66));
        instructionLabel.setBounds(WIDTH / 2 - 180, 530, 400, 25);
        add(instructionLabel);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制天空渐变
        GradientPaint skyGradient = new GradientPaint(
            0, 0, new Color(135, 206, 235),
            0, WATER_HEIGHT - 50, new Color(200, 230, 255)
        );
        g2d.setPaint(skyGradient);
        g2d.fillRect(0, 0, WIDTH, WATER_HEIGHT);

        // 绘制太阳
        g2d.setColor(new Color(255, 223, 0));
        g2d.fillOval(650, 60, 80, 80);
        g2d.setColor(new Color(255, 248, 220));
        g2d.fillOval(655, 65, 70, 70);

        // 绘制云朵
        drawCloud(g2d, 100, 80, 0.8);
        drawCloud(g2d, 300, 50, 1.0);
        drawCloud(g2d, 500, 100, 0.7);

        // 绘制海面
        GradientPaint waterGradient = new GradientPaint(
            0, WATER_HEIGHT, new Color(0, 100, 180),
            0, HEIGHT, new Color(0, 50, 100)
        );
        g2d.setPaint(waterGradient);
        g2d.fillRect(0, WATER_HEIGHT, WIDTH, HEIGHT - WATER_HEIGHT);

        // 绘制波浪
        g2d.setColor(new Color(0, 150, 200, 200));
        for (int x = 0; x < WIDTH; x += 20) {
            int waveY = WATER_HEIGHT + (int) (10 * Math.sin((x + waveOffset) * 0.05));
            g2d.fillRect(x, waveY, 20, 5);
        }

        // 绘制海岸/沙滩
        g2d.setColor(new Color(244, 208, 63));
        g2d.fillRect(0, HEIGHT - 30, WIDTH, 30);
        g2d.setColor(new Color(218, 165, 32));
        for (int i = 0; i < 20; i++) {
            int x = (int) (Math.random() * WIDTH);
            int y = HEIGHT - 25 + (int) (Math.random() * 20);
            g2d.fillOval(x, y, 3, 3);
        }
    }

    private void drawCloud(Graphics2D g2d, int x, int y, double scale) {
        g2d.setColor(Color.WHITE);
        int s = (int) (30 * scale);
        g2d.fillOval(x, y, s * 2, s);
        g2d.fillOval(x + s, y - s / 2, s * 2, s);
        g2d.fillOval(x + s * 2, y, s * 2, s);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        waveOffset += 2;
        if (waveOffset > 100) {
            waveOffset = 0;
        }
        repaint();
    }

    public void stopAnimation() {
        if (timer != null) {
            timer.stop();
        }
    }
}