package com.fishing;

import javax.swing.*;
import java.awt.*;

public class FishingGame extends JFrame {
    private GameState currentState;
    private StartPanel startPanel;
    private PlayPanel playPanel;
    private GameOverPanel gameOverPanel;
    private CollectionPanel collectionPanel;
    private ScoreManager scoreManager;
    private FishCollection fishCollection;

    public FishingGame() {
        setTitle("海边钓鱼");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        // 初始化管理器
        scoreManager = new ScoreManager();
        fishCollection = new FishCollection();
        
        // 创建面板
        startPanel = new StartPanel(this);
        playPanel = new PlayPanel(this);
        gameOverPanel = new GameOverPanel(this);
        collectionPanel = new CollectionPanel(this);
        
        // 设置初始状态
        setGameState(GameState.START);
        
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void setGameState(GameState state) {
        this.currentState = state;
        
        // 移除所有面板
        getContentPane().removeAll();
        
        switch (state) {
            case START:
                getContentPane().add(startPanel);
                break;
            case PLAYING:
                getContentPane().add(playPanel);
                playPanel.startGame();
                break;
            case GAME_OVER:
                getContentPane().add(gameOverPanel);
                gameOverPanel.setScore(playPanel.getScore());
                break;
            case COLLECTION:
                getContentPane().add(collectionPanel);
                collectionPanel.updateCollection();
                break;
        }
        
        revalidate();
        repaint();
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public FishCollection getFishCollection() {
        return fishCollection;
    }

    public PlayPanel getPlayPanel() {
        return playPanel;
    }

    public static void main(String[] args) {
        // 设置外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 在EDT中启动
        SwingUtilities.invokeLater(() -> {
            new FishingGame();
        });
    }
}