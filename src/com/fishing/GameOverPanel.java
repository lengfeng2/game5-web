package com.fishing;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GameOverPanel extends JPanel implements ActionListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    private FishingGame game;
    private Timer timer;
    private int waveOffset;
    private int score;
    private int highScore;
    private boolean isNewHighScore;

    private JLabel scoreLabel;
    private JLabel highScoreLabel;
    private JLabel resultLabel;
    private JButton retryButton;
    private JButton startButton;
    private JButton collectionButton;

    public GameOverPanel(FishingGame game) {
        this.game = game;
        this.waveOffset = 0;
        this.score = 0;
        this.highScore = 0;

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setLayout(null);
        setBackground(new Color(135, 206, 235));

        createUIComponents();

        timer = new Timer(50, this);
        timer.start();
    }

    private void createUIComponents() {
        // 结果标题
        resultLabel = new JLabel("游戏结束");
        resultLabel.setFont(new Font("微软雅黑", Font.BOLD, 48));
        resultLabel.setForeground(new Color(25, 118, 210));
        resultLabel.setBounds(WIDTH / 2 - 140, 80, 300, 60);
        add(resultLabel);

        // 分数显示
        scoreLabel = new JLabel("本次得分: 0");
        scoreLabel.setFont(new Font("微软雅黑", Font.BOLD, 32));
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setBounds(WIDTH / 2 - 120, 180, 300, 50);
        add(scoreLabel);

        // 最高分显示
        highScoreLabel = new JLabel("最高分: 0");
        highScoreLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        highScoreLabel.setForeground(new Color(255, 215, 0));
        highScoreLabel.setBounds(WIDTH / 2 - 80, 250, 200, 40);
        add(highScoreLabel);

        // 新纪录提示
        JLabel newRecordLabel = new JLabel("恭喜！新纪录！");
        newRecordLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        newRecordLabel.setForeground(new Color(255, 193, 7));
        newRecordLabel.setBounds(WIDTH / 2 - 110, 310, 250, 40);
        newRecordLabel.setVisible(false);
        newRecordLabel.setName("newRecordLabel");
        add(newRecordLabel);

        // 重试按钮
        retryButton = new JButton("再来一次");
        retryButton.setFont(new Font("微软雅黑", Font.BOLD, 22));
        retryButton.setBounds(WIDTH / 2 - 100, 380, 200, 50);
        retryButton.setBackground(new Color(76, 175, 80));
        retryButton.setForeground(Color.WHITE);
        retryButton.setFocusPainted(false);
        retryButton.addActionListener(e -> {
            game.setGameState(GameState.PLAYING);
        });
        add(retryButton);

        // 返回主页按钮
        startButton = new JButton("返回主页");
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 18));
        startButton.setBounds(WIDTH / 2 - 100, 450, 200, 45);
        startButton.setBackground(new Color(33, 150, 243));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> {
            game.setGameState(GameState.START);
        });
        add(startButton);

        // 图鉴按钮
        collectionButton = new JButton("查看图鉴");
        collectionButton.setFont(new Font("微软雅黑", Font.BOLD, 18));
        collectionButton.setBounds(WIDTH / 2 - 100, 515, 200, 45);
        collectionButton.setBackground(new Color(156, 39, 176));
        collectionButton.setForeground(Color.WHITE);
        collectionButton.setFocusPainted(false);
        collectionButton.addActionListener(e -> {
            game.setGameState(GameState.COLLECTION);
        });
        add(collectionButton);
    }

    public void setScore(int score) {
        this.score = score;
        this.highScore = game.getScoreManager().getHighScore();
        this.isNewHighScore = game.getScoreManager().isNewHighScore(score);

        scoreLabel.setText("本次得分: " + score);
        highScoreLabel.setText("最高分: " + highScore);

        // 显示新纪录提示
        Component[] components = getComponents();
        for (Component comp : components) {
            if (comp instanceof JLabel && "newRecordLabel".equals(comp.getName())) {
                JLabel newRecordLabel = (JLabel) comp;
                newRecordLabel.setVisible(isNewHighScore);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制背景
        drawBackground(g2d);

        // 绘制装饰性元素
        drawDecorations(g2d);
    }

    private void drawBackground(Graphics2D g2d) {
        // 天空渐变
        GradientPaint skyGradient = new GradientPaint(
            0, 0, new Color(135, 206, 235),
            0, HEIGHT, new Color(200, 230, 255)
        );
        g2d.setPaint(skyGradient);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        // 太阳
        g2d.setColor(new Color(255, 223, 0, 150));
        g2d.fillOval(650, 60, 80, 80);

        // 云朵
        drawCloud(g2d, 100, 80, 0.8);
        drawCloud(g2d, 500, 100, 0.7);

        // 海面
        GradientPaint waterGradient = new GradientPaint(
            0, 400, new Color(0, 100, 180, 100),
            0, HEIGHT, new Color(0, 50, 100, 100)
        );
        g2d.setPaint(waterGradient);
        g2d.fillRect(0, 400, WIDTH, HEIGHT - 400);

        // 波浪
        g2d.setColor(new Color(0, 150, 200, 80));
        for (int x = 0; x < WIDTH; x += 20) {
            int waveY = 400 + (int) (10 * Math.sin((x + waveOffset) * 0.05));
            g2d.fillRect(x, waveY, 20, 5);
        }
    }

    private void drawCloud(Graphics2D g2d, int x, int y, double scale) {
        g2d.setColor(new Color(255, 255, 255, 180));
        int s = (int) (30 * scale);
        g2d.fillOval(x, y, s * 2, s);
        g2d.fillOval(x + s, y - s / 2, s * 2, s);
        g2d.fillOval(x + s * 2, y, s * 2, s);
    }

    private void drawDecorations(Graphics2D g2d) {
        // 如果是新纪录，添加庆祝效果
        if (isNewHighScore) {
            long time = System.currentTimeMillis();
            
            // 绘制彩带
            for (int i = 0; i < 5; i++) {
                int x = (int) (100 + i * 150 + Math.sin(time * 0.002 + i) * 20);
                int y = (int) (500 + Math.cos(time * 0.003 + i) * 10);
                g2d.setColor(new Color(
                    (int) (100 + Math.sin(time * 0.001 + i) * 155),
                    (int) (100 + Math.cos(time * 0.001 + i) * 155),
                    (int) (100 + Math.sin(time * 0.001 + i + 1) * 155)
                ));
                g2d.fillOval(x, y, 15, 15);
            }

            // 星星
            for (int i = 0; i < 8; i++) {
                int starX = (int) (50 + i * 100 + Math.sin(time * 0.001 + i * 0.5) * 30);
                int starY = (int) (350 + Math.cos(time * 0.0015 + i) * 20);
                drawStar(g2d, starX, starY, 8, 4, 5);
            }
        }
    }

    private void drawStar(Graphics2D g2d, int x, int y, int outerRadius, int innerRadius, int numPoints) {
        int[] xPoints = new int[numPoints * 2];
        int[] yPoints = new int[numPoints * 2];

        for (int i = 0; i < numPoints * 2; i++) {
            double angle = i * Math.PI / numPoints - Math.PI / 2;
            int radius = (i % 2 == 0) ? outerRadius : innerRadius;
            xPoints[i] = x + (int) (radius * Math.cos(angle));
            yPoints[i] = y + (int) (radius * Math.sin(angle));
        }

        g2d.setColor(new Color(255, 215, 0));
        g2d.fillPolygon(xPoints, yPoints, numPoints * 2);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        waveOffset += 2;
        if (waveOffset > 100) {
            waveOffset = 0;
        }
        repaint();
    }
}