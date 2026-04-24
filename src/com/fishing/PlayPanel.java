package com.fishing;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class PlayPanel extends JPanel implements ActionListener, MouseListener, MouseMotionListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int WATER_HEIGHT = 150;
    private static final int GAME_TIME = 90; // 90秒游戏时间

    private FishingGame game;
    private Timer gameTimer;
    private Timer spawnTimer;
    private Random random;

    // 游戏状态
    private int score;
    private int timeLeft;
    private boolean isGameOver;
    private boolean scoreDoubleActive;
    private long scoreDoubleEndTime;
    private int hookSizeBoost;
    private long hookSizeEndTime;
    private boolean magnetActive;
    private long magnetEndTime;

    // 鱼群
    private ArrayList<Fish> fishList;
    private int maxFishCount;

    // 道具
    private ArrayList<Item> itemList;

    // 钓鱼竿
    private int hookX;
    private int hookY;
    private int hookSpeed;
    private boolean isHookDown;
    private boolean isHookUp;
    private int hookSize;
    private Fish caughtFish;
    private Point mousePoint;

    // 动画效果
    private String caughtMessage;
    private long messageTime;
    private int waveOffset;

    public PlayPanel(FishingGame game) {
        this.game = game;
        this.random = new Random();
        this.fishList = new ArrayList<>();
        this.itemList = new ArrayList<>();
        this.maxFishCount = 8;
        this.mousePoint = new Point(WIDTH / 2, 0);

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(135, 206, 235));
        addMouseListener(this);
        addMouseMotionListener(this);
        setFocusable(true);
        setLayout(null);

        // 游戏计时器
        gameTimer = new Timer(16, this); // ~60 FPS
    }

    public void startGame() {
        // 重置游戏状态
        score = 0;
        timeLeft = GAME_TIME;
        isGameOver = false;
        scoreDoubleActive = false;
        hookSizeBoost = 0;
        magnetActive = false;

        // 重置钓鱼竿
        hookX = WIDTH / 2;
        hookY = 0;
        hookSpeed = 5;
        isHookDown = false;
        isHookUp = false;
        hookSize = 20;
        caughtFish = null;

        // 清空鱼群和道具
        fishList.clear();
        itemList.clear();
        caughtMessage = null;

        // 启动计时器
        gameTimer.start();

        // 启动鱼群生成计时器
        if (spawnTimer != null) {
            spawnTimer.stop();
        }
        spawnTimer = new Timer(2000, e -> spawnFish());
        spawnTimer.start();

        // 启动道具生成计时器
        Timer itemSpawnTimer = new Timer(10000, e -> spawnItem());
        itemSpawnTimer.start();

        // 启动倒计时
        Timer countdownTimer = new Timer(1000, e -> {
            if (!isGameOver) {
                timeLeft--;
                if (timeLeft <= 0) {
                    endGame();
                }
            }
        });
        countdownTimer.start();
    }

    private void spawnFish() {
        if (isGameOver) return;

        // 根据概率生成鱼
        double rand = random.nextDouble();
        FishType selectedType = null;

        if (rand < FishType.LEGENDARY_FISH.getSpawnRate()) {
            selectedType = FishType.LEGENDARY_FISH;
        } else if (rand < FishType.LEGENDARY_FISH.getSpawnRate() + FishType.RARE_FISH3.getSpawnRate()) {
            selectedType = FishType.RARE_FISH3;
        } else if (rand < FishType.LEGENDARY_FISH.getSpawnRate() + FishType.RARE_FISH3.getSpawnRate() + FishType.RARE_FISH2.getSpawnRate()) {
            selectedType = FishType.RARE_FISH2;
        } else if (rand < FishType.LEGENDARY_FISH.getSpawnRate() + FishType.RARE_FISH3.getSpawnRate() + FishType.RARE_FISH2.getSpawnRate() + FishType.RARE_FISH1.getSpawnRate()) {
            selectedType = FishType.RARE_FISH1;
        } else if (rand < 0.15) {
            selectedType = FishType.LARGE_FISH;
        } else if (rand < 0.45) {
            selectedType = FishType.MEDIUM_FISH;
        } else {
            selectedType = FishType.SMALL_FISH;
        }

        // 添加鱼
        if (fishList.size() < maxFishCount) {
            fishList.add(new Fish(selectedType, WIDTH, HEIGHT));
        }
    }

    private void spawnItem() {
        if (isGameOver) return;

        if (random.nextDouble() < 0.3) { // 30%概率生成道具
            ItemType[] types = ItemType.values();
            ItemType selectedType = types[random.nextInt(types.length)];
            itemList.add(new Item(selectedType, WIDTH));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制背景
        drawBackground(g2d);

        // 绘制鱼群
        for (Fish fish : fishList) {
            fish.draw(g2d);
        }

        // 绘制道具
        for (Item item : itemList) {
            item.draw(g2d);
        }

        // 绘制钓鱼线和鱼钩
        drawFishingRod(g2d);

        // 绘制UI
        drawUI(g2d);

        // 绘制捕获消息
        if (caughtMessage != null && System.currentTimeMillis() - messageTime < 2000) {
            long elapsed = System.currentTimeMillis() - messageTime;
            float alpha = 1.0f - (float) elapsed / 2000f;
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("微软雅黑", Font.BOLD, 28));
            FontMetrics fm = g2d.getFontMetrics();
            int x = WIDTH / 2 - fm.stringWidth(caughtMessage) / 2;
            int y = (int) (hookY - 30 - elapsed * 0.05);
            g2d.drawString(caughtMessage, x, y);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }

    private void drawBackground(Graphics2D g2d) {
        // 天空
        GradientPaint skyGradient = new GradientPaint(
            0, 0, new Color(135, 206, 235),
            0, WATER_HEIGHT, new Color(200, 230, 255)
        );
        g2d.setPaint(skyGradient);
        g2d.fillRect(0, 0, WIDTH, WATER_HEIGHT);

        // 太阳
        g2d.setColor(new Color(255, 223, 0));
        g2d.fillOval(650, 30, 60, 60);
        g2d.setColor(new Color(255, 248, 220));
        g2d.fillOval(655, 35, 50, 50);

        // 海水
        GradientPaint waterGradient = new GradientPaint(
            0, WATER_HEIGHT, new Color(0, 100, 180),
            0, HEIGHT, new Color(0, 50, 100)
        );
        g2d.setPaint(waterGradient);
        g2d.fillRect(0, WATER_HEIGHT, WIDTH, HEIGHT - WATER_HEIGHT);

        // 波浪
        g2d.setColor(new Color(0, 150, 200, 150));
        for (int x = 0; x < WIDTH; x += 15) {
            int waveY = WATER_HEIGHT + (int) (8 * Math.sin((x + waveOffset) * 0.06));
            g2d.fillRect(x, waveY, 15, 4);
        }

        // 海底沙子
        g2d.setColor(new Color(244, 208, 63, 100));
        g2d.fillRect(0, HEIGHT - 40, WIDTH, 40);
    }

    private void drawFishingRod(Graphics2D g2d) {
        // 绘制鱼线（从船边到鱼钩）
        int boatX = hookX;
        int boatY = WATER_HEIGHT - 20;

        g2d.setColor(Color.DARK_GRAY);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(boatX, boatY, hookX, hookY);

        // 绘制鱼钩
        int currentHookSize = hookSize + hookSizeBoost;
        
        if (caughtFish != null) {
            // 钓到鱼时显示鱼
            g2d.setColor(caughtFish.getType().getColor());
            g2d.fillOval(hookX - 15, hookY - 10, 30, 20);
        } else {
            // 正常鱼钩
            g2d.setColor(Color.DARK_GRAY);
            g2d.fillOval(hookX - currentHookSize / 2, hookY - currentHookSize / 2, currentHookSize, currentHookSize);
            
            // 鱼钩反光
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.fillOval(hookX - currentHookSize / 4, hookY - currentHookSize / 4, currentHookSize / 2, currentHookSize / 2);
        }

        // 绘制小船
        drawBoat(g2d, boatX - 40, boatY - 30);
    }

    private void drawBoat(Graphics2D g2d, int x, int y) {
        // 船身
        g2d.setColor(new Color(139, 69, 19));
        int[] boatX = {x, x + 80, x + 70, x + 10};
        int[] boatY = {y + 30, y + 30, y + 50, y + 50};
        g2d.fillPolygon(boatX, boatY, 4);

        // 船舱
        g2d.setColor(new Color(160, 82, 45));
        g2d.fillRect(x + 25, y + 10, 30, 20);

        // 桅杆和帆
        g2d.setColor(new Color(139, 69, 19));
        g2d.fillRect(x + 39, y - 40, 3, 50);
        
        g2d.setColor(Color.WHITE);
        int[] sailX = {x + 42, x + 65, x + 42};
        int[] sailY = {y - 35, y - 10, y - 5};
        g2d.fillPolygon(sailX, sailY, 3);
    }

    private void drawUI(Graphics2D g2d) {
        // 半透明背景
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillRect(10, 10, 180, 80);

        // 分数
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 20));
        g2d.drawString("分数: " + score, 20, 40);

        // 时间
        String timeText = "时间: " + timeLeft + "秒";
        if (timeLeft <= 10) {
            g2d.setColor(Color.RED);
        } else {
            g2d.setColor(Color.WHITE);
        }
        g2d.drawString(timeText, 20, 70);

        // 道具状态显示
        int yOffset = 10;
        if (scoreDoubleActive) {
            long remaining = (scoreDoubleEndTime - System.currentTimeMillis()) / 1000;
            g2d.setColor(new Color(255, 215, 0, 180));
            g2d.fillRect(WIDTH - 200, yOffset, 190, 30);
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("微软雅黑", Font.BOLD, 14));
            g2d.drawString("双倍分数: " + remaining + "秒", WIDTH - 190, yOffset + 22);
            yOffset += 35;
        }

        if (hookSizeBoost > 0) {
            long remaining = (hookSizeEndTime - System.currentTimeMillis()) / 1000;
            g2d.setColor(new Color(33, 150, 243, 180));
            g2d.fillRect(WIDTH - 200, yOffset, 190, 30);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("微软雅黑", Font.BOLD, 14));
            g2d.drawString("鱼钩扩大: " + remaining + "秒", WIDTH - 190, yOffset + 22);
            yOffset += 35;
        }

        if (magnetActive) {
            long remaining = (magnetEndTime - System.currentTimeMillis()) / 1000;
            g2d.setColor(new Color(156, 39, 176, 180));
            g2d.fillRect(WIDTH - 200, yOffset, 190, 30);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("微软雅黑", Font.BOLD, 14));
            g2d.drawString("磁铁效果: " + remaining + "秒", WIDTH - 190, yOffset + 22);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (isGameOver) return;

        // 更新波浪
        waveOffset += 2;

        // 更新鱼钩位置
        updateHook();

        // 更新鱼群
        updateFish();

        // 更新道具
        updateItems();

        // 检查道具状态
        checkItemStatus();

        repaint();
    }

    private void updateHook() {
        if (isHookDown) {
            hookY += hookSpeed;
            // 限制下潜深度
            if (hookY > HEIGHT - 60) {
                hookY = HEIGHT - 60;
                isHookDown = false;
                isHookUp = true;
            }
        } else if (isHookUp) {
            hookY -= hookSpeed;
            // 回到水面
            if (hookY <= WATER_HEIGHT) {
                hookY = WATER_HEIGHT;
                isHookUp = false;

                // 检查是否钓到鱼
                if (caughtFish != null) {
                    int fishScore = caughtFish.getType().getScore();
                    if (scoreDoubleActive) {
                        fishScore *= 2;
                    }
                    score += fishScore;

                    // 添加到图鉴
                    game.getFishCollection().addFish(caughtFish.getType());

                    // 显示捕获消息
                    caughtMessage = "钓到 " + caughtFish.getType().getName() + "! +" + fishScore;
                    messageTime = System.currentTimeMillis();

                    caughtFish = null;
                }
            }
        }
    }

    private void updateFish() {
        // 更新鱼的位置
        Iterator<Fish> fishIterator = fishList.iterator();
        while (fishIterator.hasNext()) {
            Fish fish = fishIterator.next();
            fish.update(WIDTH, HEIGHT);

            // 磁铁效果：吸引附近的鱼
            if (magnetActive && isHookDown) {
                double dx = hookX - fish.getX();
                double dy = hookY - fish.getY();
                double dist = Math.sqrt(dx * dx + dy * dy);
                if (dist < 150 && dist > 0) {
                    // 向鱼钩移动
                    fish.update(WIDTH, HEIGHT);
                }
            }

            // 移除超出屏幕的鱼
            if (!fish.isAlive()) {
                fishIterator.remove();
            }

            // 碰撞检测（鱼钩和鱼）
            if (caughtFish == null && (isHookDown || isHookUp)) {
                Rectangle hookBounds = new Rectangle(
                    hookX - (hookSize + hookSizeBoost) / 2,
                    hookY - (hookSize + hookSizeBoost) / 2,
                    hookSize + hookSizeBoost,
                    hookSize + hookSizeBoost
                );

                if (hookBounds.intersects(fish.getBounds())) {
                    // 钓到鱼了
                    caughtFish = fish;
                    fishIterator.remove();
                    isHookDown = false;
                    isHookUp = true;
                }
            }
        }
    }

    private void updateItems() {
        Iterator<Item> itemIterator = itemList.iterator();
        while (itemIterator.hasNext()) {
            Item item = itemIterator.next();
            item.update(HEIGHT);

            // 碰撞检测（鱼钩和道具）
            if (isHookDown || isHookUp) {
                Rectangle hookBounds = new Rectangle(
                    hookX - hookSize / 2,
                    hookY - hookSize / 2,
                    hookSize,
                    hookSize
                );

                if (hookBounds.intersects(item.getBounds())) {
                    // 获得道具
                    applyItem(item.getType());
                    itemIterator.remove();
                }
            }

            // 移除消失的道具
            if (!item.isActive()) {
                itemIterator.remove();
            }
        }
    }

    private void applyItem(ItemType itemType) {
        switch (itemType) {
            case TIME_EXTEND:
                timeLeft += 5;
                caughtMessage = "时间 +5秒!";
                messageTime = System.currentTimeMillis();
                break;
            case SCORE_DOUBLE:
                scoreDoubleActive = true;
                scoreDoubleEndTime = System.currentTimeMillis() + 30000;
                caughtMessage = "双倍分数激活(30秒)!";
                messageTime = System.currentTimeMillis();
                break;
            case HOOK_ENLARGE:
                hookSizeBoost = 15;
                hookSizeEndTime = System.currentTimeMillis() + 20000;
                caughtMessage = "鱼钩扩大激活(20秒)!";
                messageTime = System.currentTimeMillis();
                break;
            case FISH_MAGNET:
                magnetActive = true;
                magnetEndTime = System.currentTimeMillis() + 15000;
                caughtMessage = "磁铁效果激活(15秒)!";
                messageTime = System.currentTimeMillis();
                break;
        }
    }

    private void checkItemStatus() {
        long now = System.currentTimeMillis();
        if (scoreDoubleActive && now > scoreDoubleEndTime) {
            scoreDoubleActive = false;
        }
        if (hookSizeBoost > 0 && now > hookSizeEndTime) {
            hookSizeBoost = 0;
        }
        if (magnetActive && now > magnetEndTime) {
            magnetActive = false;
        }
    }

    private void endGame() {
        isGameOver = true;
        gameTimer.stop();
        if (spawnTimer != null) {
            spawnTimer.stop();
        }

        // 保存最高分
        game.getScoreManager().saveHighScore(score);

        // 切换到结算页
        game.setGameState(GameState.GAME_OVER);
    }

    public int getScore() {
        return score;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (isGameOver) return;

        // 点击控制钓鱼竿
        if (!isHookDown && !isHookUp) {
            // 开始下钩
            hookX = e.getX();
            hookY = WATER_HEIGHT;
            isHookDown = true;
        } else if (isHookDown) {
            // 点击收杆
            isHookDown = false;
            isHookUp = true;
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {}

    @Override
    public void mouseReleased(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void mouseDragged(MouseEvent e) {}

    @Override
    public void mouseMoved(MouseEvent e) {
        mousePoint = e.getPoint();
    }
}