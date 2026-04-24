package com.fishing;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Set;

public class CollectionPanel extends JPanel implements ActionListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int ITEMS_PER_PAGE = 4;

    private FishingGame game;
    private Timer timer;
    private int waveOffset;
    private int currentPage;
    private int totalPages;
    private FishType[] rareFishTypes;

    private JPanel collectionGrid;
    private JLabel pageLabel;
    private JButton prevButton;
    private JButton nextButton;
    private JButton backButton;
    private JLabel titleLabel;
    private JLabel progressLabel;

    public CollectionPanel(FishingGame game) {
        this.game = game;
        this.waveOffset = 0;
        this.currentPage = 0;

        // 获取所有稀有鱼
        java.util.List<FishType> rareList = new java.util.ArrayList<>();
        for (FishType type : FishType.values()) {
            if (type.isRare()) {
                rareList.add(type);
            }
        }
        rareFishTypes = rareList.toArray(new FishType[0]);
        totalPages = (int) Math.ceil((double) rareFishTypes.length / ITEMS_PER_PAGE);
        if (totalPages == 0) totalPages = 1;

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setLayout(null);
        setBackground(new Color(135, 206, 235));

        createUIComponents();

        timer = new Timer(50, this);
        timer.start();
    }

    private void createUIComponents() {
        // 标题
        titleLabel = new JLabel("鱼图鉴");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 36));
        titleLabel.setForeground(new Color(25, 118, 210));
        titleLabel.setBounds(WIDTH / 2 - 80, 30, 200, 50);
        add(titleLabel);

        // 进度显示
        progressLabel = new JLabel();
        progressLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        progressLabel.setForeground(Color.WHITE);
        progressLabel.setBounds(WIDTH / 2 - 100, 80, 250, 30);
        add(progressLabel);

        // 创建图鉴网格
        collectionGrid = new JPanel();
        collectionGrid.setBounds(50, 120, WIDTH - 100, 400);
        collectionGrid.setLayout(new GridLayout(2, 2, 20, 20));
        collectionGrid.setOpaque(false);
        add(collectionGrid);

        // 分页按钮
        prevButton = new JButton("上一页");
        prevButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        prevButton.setBounds(WIDTH / 2 - 130, 530, 100, 35);
        prevButton.setBackground(new Color(33, 150, 243));
        prevButton.setForeground(Color.WHITE);
        prevButton.setFocusPainted(false);
        prevButton.addActionListener(e -> {
            if (currentPage > 0) {
                currentPage--;
                updateCollection();
            }
        });
        add(prevButton);

        pageLabel = new JLabel("第 1 页 / 共 1 页");
        pageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        pageLabel.setForeground(Color.WHITE);
        pageLabel.setBounds(WIDTH / 2 - 60, 530, 150, 35);
        pageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(pageLabel);

        nextButton = new JButton("下一页");
        nextButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nextButton.setBounds(WIDTH / 2 + 30, 530, 100, 35);
        nextButton.setBackground(new Color(33, 150, 243));
        nextButton.setForeground(Color.WHITE);
        nextButton.setFocusPainted(false);
        nextButton.addActionListener(e -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                updateCollection();
            }
        });
        add(nextButton);

        // 返回按钮
        backButton = new JButton("返回");
        backButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        backButton.setBounds(680, 20, 100, 40);
        backButton.setBackground(new Color(244, 67, 54));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            game.setGameState(GameState.START);
        });
        add(backButton);

        updateCollection();
    }

    public void updateCollection() {
        // 清空网格
        collectionGrid.removeAll();

        Set<String> collectedFish = game.getFishCollection().getCollectedFish();
        int collectedCount = collectedFish.size();
        int totalRare = game.getFishCollection().getTotalRareFish();

        // 更新进度
        progressLabel.setText("收集进度: " + collectedCount + " / " + totalRare);

        // 更新分页
        pageLabel.setText("第 " + (currentPage + 1) + " 页 / 共 " + totalPages + " 页");

        // 更新按钮状态
        prevButton.setEnabled(currentPage > 0);
        nextButton.setEnabled(currentPage < totalPages - 1);

        // 添加鱼卡片
        int startIndex = currentPage * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, rareFishTypes.length);

        for (int i = startIndex; i < endIndex; i++) {
            FishType type = rareFishTypes[i];
            boolean isCollected = collectedFish.contains(type.getName());
            JPanel card = createFishCard(type, isCollected);
            collectionGrid.add(card);
        }

        // 如果没有足够的卡片，填充空卡片
        for (int i = endIndex; i < startIndex + ITEMS_PER_PAGE; i++) {
            JPanel emptyCard = new JPanel();
            emptyCard.setOpaque(false);
            collectionGrid.add(emptyCard);
        }

        collectionGrid.revalidate();
        collectionGrid.repaint();
    }

    private JPanel createFishCard(FishType type, boolean isCollected) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(new LineBorder(isCollected ? type.getColor() : Color.GRAY, 3));
        card.setBackground(isCollected ? new Color(255, 255, 255, 230) : new Color(200, 200, 200, 180));

        // 顶部：鱼名称
        JPanel namePanel = new JPanel();
        namePanel.setOpaque(false);
        JLabel nameLabel = new JLabel(type.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        nameLabel.setForeground(isCollected ? type.getColor() : Color.GRAY);
        namePanel.add(nameLabel);
        card.add(namePanel, BorderLayout.NORTH);

        // 中间：鱼的图片（绘制）
        JPanel fishPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;

                if (isCollected) {
                    // 绘制鱼
                    g2d.setColor(type.getColor());
                    
                    // 鱼身体
                    int fishWidth = type.getWidth() * 2;
                    int fishHeight = type.getHeight() * 2;
                    int fishX = centerX - fishWidth / 2;
                    int fishY = centerY - fishHeight / 2;
                    
                    // 鱼身体
                    g2d.fillOval(fishX, fishY + fishHeight / 4, fishWidth, fishHeight / 2);
                    
                    // 鱼头
                    g2d.fillOval(fishX + fishWidth * 7 / 10, fishY + fishHeight / 10, 
                        fishWidth * 4 / 10, fishHeight * 8 / 10);
                    
                    // 鱼尾
                    int[] tailX = {fishX - fishWidth / 5, fishX, fishX};
                    int[] tailY = {fishY + fishHeight / 2, fishY + fishHeight / 5, fishY + fishHeight * 4 / 5};
                    g2d.fillPolygon(tailX, tailY, 3);
                    
                    // 眼睛
                    g2d.setColor(Color.WHITE);
                    g2d.fillOval(fishX + fishWidth * 85 / 100, fishY + fishHeight * 35 / 100, 8, 8);
                    g2d.setColor(Color.BLACK);
                    g2d.fillOval(fishX + fishWidth * 87 / 100, fishY + fishHeight * 37 / 100, 5, 5);
                    
                    // 发光效果
                    g2d.setColor(new Color(255, 215, 0, 80));
                    g2d.setStroke(new BasicStroke(3));
                    g2d.drawOval(fishX - 8, fishY - 8, fishWidth + 16, fishHeight + 16);
                } else {
                    // 未收集：显示问号
                    g2d.setColor(Color.GRAY);
                    g2d.setFont(new Font("Arial", Font.BOLD, 48));
                    FontMetrics fm = g2d.getFontMetrics();
                    String question = "?";
                    int x = centerX - fm.stringWidth(question) / 2;
                    int y = centerY + fm.getAscent() / 2;
                    g2d.drawString(question, x, y);
                }
            }
        };
        fishPanel.setOpaque(false);
        card.add(fishPanel, BorderLayout.CENTER);

        // 底部：信息
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(2, 1));
        infoPanel.setOpaque(false);

        JLabel scoreLabel = new JLabel("分数: " + type.getScore());
        scoreLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        scoreLabel.setForeground(isCollected ? new Color(76, 175, 80) : Color.GRAY);
        scoreLabel.setHorizontalAlignment(SwingConstants.CENTER);
        infoPanel.add(scoreLabel);

        JLabel statusLabel = new JLabel(isCollected ? "已收集 ✓" : "未收集");
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        statusLabel.setForeground(isCollected ? new Color(76, 175, 80) : Color.GRAY);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        infoPanel.add(statusLabel);

        card.add(infoPanel, BorderLayout.SOUTH);

        return card;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制背景
        drawBackground(g2d);
    }

    private void drawBackground(Graphics2D g2d) {
        // 天空渐变
        GradientPaint skyGradient = new GradientPaint(
            0, 0, new Color(135, 206, 235),
            0, HEIGHT, new Color(200, 230, 255)
        );
        g2d.setPaint(skyGradient);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        // 云朵
        drawCloud(g2d, 50, 50, 0.6);
        drawCloud(g2d, 600, 80, 0.5);

        // 海面
        GradientPaint waterGradient = new GradientPaint(
            0, 500, new Color(0, 100, 180, 80),
            0, HEIGHT, new Color(0, 50, 100, 80)
        );
        g2d.setPaint(waterGradient);
        g2d.fillRect(0, 500, WIDTH, HEIGHT - 500);

        // 波浪
        g2d.setColor(new Color(0, 150, 200, 60));
        for (int x = 0; x < WIDTH; x += 20) {
            int waveY = 500 + (int) (8 * Math.sin((x + waveOffset) * 0.05));
            g2d.fillRect(x, waveY, 20, 4);
        }
    }

    private void drawCloud(Graphics2D g2d, int x, int y, double scale) {
        g2d.setColor(new Color(255, 255, 255, 150));
        int s = (int) (25 * scale);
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
}