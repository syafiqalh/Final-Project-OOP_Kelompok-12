package com.kelompok12.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kelompok12.frontend.observers.EventBus;
import com.kelompok12.frontend.observers.GameObserver;
import com.kelompok12.frontend.systems.AssetManager;
import com.kelompok12.frontend.core.GameViewport;

public class GameHUD implements GameObserver {
    private SpriteBatch batch;
    private BitmapFont font;
    private AssetManager assets;

    private int playerHp = 100;
    private int playerMaxHp = 100;
    private int score = 0;
    private float timeRemaining = 300f;
    private int wave = 1;
    private int maxWave = 5;

    private boolean bossActive = false;
    private int bossHp = 10000;
    private int bossMaxHp = 10000;
    private int bossPhase = 1;

    // Status EXP & Level
    private int currentExp = 0;
    private int maxExp = 100;
    private int currentLevel = 1;

    public GameHUD() {
        this.batch = new SpriteBatch();
        this.font = new BitmapFont();
        this.font.getData().setScale(1.0f);
        this.assets = AssetManager.getInstance();

        EventBus.register(this);
    }

    public void render(float delta) {
        float screenW = GameViewport.WORLD_WIDTH;
        float screenH = GameViewport.WORLD_HEIGHT;

        batch.setProjectionMatrix(GameViewport.combined());
        batch.begin();

        // 1. POJOK KIRI ATAS: SCORE & WAVE (MURNI TEKS)
        font.setColor(Color.WHITE);
        font.draw(batch, "SCORE: " + String.format("%05d", score), 15, screenH - 15);
        font.draw(batch, "WAVE : " + wave + " / " + maxWave, 15, screenH - 35);

        // 2. TENGAH ATAS: TIMER ANGKA BESAR
        renderLargeTimer(screenW, screenH);

        // 3. TENGAH ATAS: BOSS BAR (HANYA MUNCUL DI WAVE 5 SAAT BOSS AKTIF)
        if (wave == 5 && bossActive && bossHp > 0) {
            renderBossBar(screenW, screenH);
        }

        // 4. POJOK KANAN ATAS: HP HATI MINECRAFT (PROPORSIONAL, TIDAK MENABRAK TIMER)
        renderPlayerHearts(screenW, screenH);

        // 5. BAWAH LAYAR: EXP PROGRESSION SHEET & LEVEL
        renderExpProgression(screenW);

        batch.end();
    }

    private void renderLargeTimer(float screenW, float screenH) {
        int minutes = Math.max(0, (int) timeRemaining / 60);
        int seconds = Math.max(0, (int) timeRemaining % 60);
        String timerStr = String.format("%02d:%02d", minutes, seconds);

        if (timeRemaining <= 30f) {
            batch.setColor(Color.RED);
        } else if (timeRemaining <= 60f) {
            batch.setColor(Color.YELLOW);
        } else {
            batch.setColor(Color.WHITE);
        }

        float digitW = 20f;
        float digitH = 28f;
        float totalTimerW = timerStr.length() * digitW;
        float startX = (screenW - totalTimerW) / 2f;
        float startY = screenH - digitH - 12f;

        for (int i = 0; i < timerStr.length(); i++) {
            char c = timerStr.charAt(i);
            String regionKey = (c == ':') ? "digit_colon" : ("digit_" + c);
            TextureRegion digitRegion = assets.getRegion(regionKey);
            if (digitRegion != null) {
                batch.draw(digitRegion, startX + (i * digitW), startY, digitW, digitH);
            }
        }
        batch.setColor(Color.WHITE);
    }

    private void renderPlayerHearts(float screenW, float screenH) {
        int totalHearts = Math.max(1, playerMaxHp / 10);
        float heartSize = 16f;
        float spacing = 17f;
        float startX = screenW - (totalHearts * spacing) - 12f;
        float startY = screenH - heartSize - 18f;

        int currentHpPool = Math.max(0, playerHp);

        for (int i = 0; i < totalHearts; i++) {
            TextureRegion regionToDraw;
            if (currentHpPool >= 10) {
                regionToDraw = assets.getRegion("heart_full");
                currentHpPool -= 10;
            } else if (currentHpPool >= 5) {
                regionToDraw = assets.getRegion("heart_half");
                currentHpPool = 0;
            } else {
                regionToDraw = assets.getRegion("heart_empty");
            }

            if (regionToDraw != null) {
                batch.draw(regionToDraw, startX + (i * spacing), startY, heartSize, heartSize);
            }
        }
    }

    private void renderBossBar(float screenW, float screenH) {
        float barW = 260f;
        float barH = 24f;
        float barX = (screenW - barW) / 2f;
        float barY = screenH - 80f; // Di bawah timer, tidak menimpa angka

        TextureRegion frame = assets.getRegion("boss_bar_frame");
        TextureRegion fill = assets.getRegion("boss_bar_fill");

        if (frame != null) {
            batch.draw(frame, barX, barY, barW, barH);
        }

        if (fill != null) {
            float hpPercent = Math.max(0f, (float) bossHp / bossMaxHp);
            float fillPaddingX = 16f;
            float fillPaddingY = 4f;
            float fillW = (barW - (fillPaddingX * 2)) * hpPercent;
            float fillH = barH - (fillPaddingY * 2);
            batch.draw(fill, barX + fillPaddingX, barY + fillPaddingY, fillW, fillH);
        }

        font.setColor(Color.GOLD);
        font.draw(batch, "PRESIDEN TIRAN - FASE " + bossPhase, barX + 35, barY + barH + 16);
    }

    private void renderExpProgression(float screenW) {
        float barW = Math.min(480f, screenW - 60f);
        float barH = 26f;
        float barX = (screenW - barW) / 2f;
        float barY = 12f;

        // Hitung persentase EXP saat ini (0.0 sampai 1.0)
        float expRatio = (maxExp > 0) ? ((float) currentExp / maxExp) : 0f;

        // Tentukan tahap sprite (0%, 25%, 50%, 75%, 100%)
        int stageIndex = 0;
        if (expRatio >= 1.0f) stageIndex = 4;
        else if (expRatio >= 0.75f) stageIndex = 3;
        else if (expRatio >= 0.50f) stageIndex = 2;
        else if (expRatio >= 0.25f) stageIndex = 1;

        TextureRegion expStageRegion = assets.getRegion("exp_stage_" + stageIndex);
        if (expStageRegion != null) {
            batch.draw(expStageRegion, barX, barY, barW, barH);
        }

        // Tampilkan label Level
        font.setColor(Color.GREEN);
        font.draw(batch, "LV." + currentLevel, barX + 10, barY + barH - 6);
    }

    @Override
    public void onPlayerHpChanged(int currentHp, int maxHp) {
        this.playerHp = currentHp;
        this.playerMaxHp = maxHp;
    }

    @Override
    public void onScoreChanged(int newScore) {
        this.score = newScore;
    }

    @Override
    public void onTimerTick(float timeRemainingSeconds) {
        this.timeRemaining = timeRemainingSeconds;
    }

    @Override
    public void onWaveChanged(int currentWave, int maxWave) {
        this.wave = currentWave;
        this.maxWave = maxWave;
    }

    @Override
    public void onBossHpChanged(int currentHp, int maxHp, int phase) {
        this.bossActive = true;
        this.bossHp = currentHp;
        this.bossMaxHp = maxHp;
        this.bossPhase = phase;
    }

    @Override
    public void onExpChanged(int currentExp, int maxExp, int level) {
        this.currentExp = currentExp;
        this.maxExp = maxExp;
        this.currentLevel = level;
    }

    public void dispose() {
        EventBus.unregister(this);
        batch.dispose();
        font.dispose();
    }
}
