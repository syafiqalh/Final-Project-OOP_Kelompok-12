package com.kelompok12.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.HashMap;
import java.util.Map;

public class AssetManager {
    private static AssetManager instance;
    private Map<String, TextureRegion> textureRegionMap;
    private Map<String, Animation<TextureRegion>> animationMap;
    private Map<String, Texture> textureMap;

    private AssetManager() {
        textureRegionMap = new HashMap<>();
        animationMap = new HashMap<>();
        textureMap = new HashMap<>();
    }

    public static AssetManager getInstance() {
        if (instance == null) {
            instance = new AssetManager();
        }
        return instance;
    }

    public Texture loadTexture(String filename) {
        if (textureMap.containsKey(filename)) {
            return textureMap.get(filename);
        }
        if (Gdx.files != null && Gdx.files.internal(filename).exists()) {
            Texture texture = new Texture(Gdx.files.internal(filename));
            textureMap.put(filename, texture);
            return texture;
        }
        return null;
    }

    public void registerRegion(String key, TextureRegion region) {
        textureRegionMap.put(key, region);
    }

    public void registerRegion(String key, String filename) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            textureRegionMap.put(key, new TextureRegion(tex));
        }
    }

    public void registerRegionFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int col) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            textureRegionMap.put(key, grid[row][col]);
        }
    }

    public void registerAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int numFrames, float frameDuration) {
        registerAnimationFromSheet(key, filename, tileWidth, tileHeight, row, 0, numFrames, frameDuration, Animation.PlayMode.LOOP);
    }

    public void registerAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int startCol, int numFrames, float frameDuration, Animation.PlayMode playMode) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            TextureRegion[] frames = new TextureRegion[numFrames];
            for (int i = 0; i < numFrames; i++) {
                frames[i] = grid[row][startCol + i];
            }
            Animation<TextureRegion> anim = new Animation<>(frameDuration, frames);
            anim.setPlayMode(playMode);
            animationMap.put(key, anim);
            textureRegionMap.put(key, frames[0]);
        }
    }

    public void registerFlippedAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int numFrames, float frameDuration, boolean flipX, boolean flipY) {
        registerFlippedAnimationFromSheet(key, filename, tileWidth, tileHeight, row, 0, numFrames, frameDuration, Animation.PlayMode.LOOP, flipX, flipY);
    }

    public void registerFlippedAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int startCol, int numFrames, float frameDuration, Animation.PlayMode playMode, boolean flipX, boolean flipY) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight
            );
            TextureRegion[] frames = new TextureRegion[numFrames];
            for (int i = 0; i < numFrames; i++) {
                TextureRegion frame = new TextureRegion(grid[row][startCol + i]);
                frame.flip(flipX, flipY);
                frames[i] = frame;
            }
            Animation<TextureRegion> anim = new Animation<>(frameDuration, frames);
            anim.setPlayMode(playMode);
            animationMap.put(key, anim);
            textureRegionMap.put(key, frames[0]);
        }
    }

    public TextureRegion getTextureRegion(String key) {
        return textureRegionMap.get(key);
    }

    public TextureRegion getRegion(String key) {
        return getTextureRegion(key);
    }

    public Animation<TextureRegion> getAnimation(String key) {
        return animationMap.get(key);
    }

    public void init() {
        registerRegion("map", "map.jpg");
        registerAnimationFromSheet("buzzer_down", "Buzzer.png", 80, 92, 0, 0, 4, 1f / 12f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("buzzer_up", "Buzzer.png", 80, 92, 1, 0, 4, 1f / 12f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("buzzer_right", "Buzzer.png", 80, 92, 2, 0, 4, 1f / 12f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("buzzer_left", "Buzzer.png", 80, 92, 3, 0, 4, 1f / 12f, Animation.PlayMode.LOOP);

        registerAnimationFromSheet("satgas_down", "Satgas.png", 64, 91, 0, 0, 4, 1f / 12f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("satgas_up", "Satgas.png", 64, 91, 1, 0, 4, 1f / 12f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("satgas_left", "Satgas.png", 64, 91, 2, 0, 4, 1f / 12f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("satgas_right", "Satgas.png", 64, 91, 3, 0, 4, 1f / 12f, Animation.PlayMode.LOOP);

        registerAnimationFromSheet("boss_down", "Boss.png", 175, 282, 0, 1, 3, 1f / 10f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("boss_left", "Boss.png", 175, 282, 1, 1, 3, 1f / 10f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("boss_right", "Boss.png", 175, 282, 2, 1, 3, 1f / 10f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("boss_up", "Boss.png", 175, 282, 3, 1, 3, 1f / 10f, Animation.PlayMode.LOOP);

        registerAnimationFromSheet("buzzer_attack_down", "Buzzer.png", 80, 92, 4, 0, 3, 1f / 12f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("buzzer_attack_up", "Buzzer.png", 80, 92, 5, 0, 3, 1f / 12f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("buzzer_attack_right", "Buzzer.png", 80, 92, 6, 0, 3, 1f / 12f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("buzzer_attack_left", "Buzzer.png", 80, 92, 7, 0, 3, 1f / 12f, Animation.PlayMode.NORMAL);

        registerAnimationFromSheet("satgas_attack_down", "Satgas.png", 64, 91, 4, 0, 2, 1f / 12f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("satgas_attack_up", "Satgas.png", 64, 91, 5, 0, 2, 1f / 12f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("satgas_attack_left", "Satgas.png", 64, 91, 6, 0, 2, 1f / 12f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("satgas_attack_right", "Satgas.png", 64, 91, 7, 0, 2, 1f / 12f, Animation.PlayMode.NORMAL);

        registerAnimationFromSheet("boss_idle_down", "Boss.png", 175, 282, 0, 0, 1, 1f / 10f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("boss_idle_left", "Boss.png", 175, 282, 1, 0, 1, 1f / 10f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("boss_idle_right", "Boss.png", 175, 282, 2, 0, 1, 1f / 10f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("boss_idle_up", "Boss.png", 175, 282, 3, 0, 1, 1f / 10f, Animation.PlayMode.NORMAL);

        registerAnimationFromSheet("boss_aura", "aura_antek_asing.png", 86, 95, 0, 0, 4, 1f / 15f, Animation.PlayMode.LOOP);

        // Nanti cukup tambahkan ini di AssetManager.java:
        registerAnimationFromSheet("player_down", "Player.png", 360, 364, 0, 0, 4, 1f / 8f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("player_up", "Player.png", 360, 364, 1, 0, 4, 1f / 8f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("player_right", "Player.png", 360, 364, 2, 0, 4, 1f / 8f, Animation.PlayMode.LOOP);
        registerAnimationFromSheet("player_left", "Player.png", 360, 364, 3, 0, 4, 1f / 8f, Animation.PlayMode.LOOP);

        // Animasi Tembak / Serang Player (Baris 4 - 7)
        registerAnimationFromSheet("player_shoot_down", "Player.png", 360, 364, 4, 0, 4, 1f / 8f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("player_shoot_up", "Player.png", 360, 364, 5, 0, 4, 1f / 8f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("player_shoot_right", "Player.png", 360, 364, 6, 0, 4, 1f / 8f, Animation.PlayMode.NORMAL);
        registerAnimationFromSheet("player_shoot_left", "Player.png", 360, 364, 7, 0, 4, 1f / 8f, Animation.PlayMode.NORMAL);

        registerRegion("bullet_player", "bullet_player.png");
        registerRegion("bullet_enemy", "tray_mbg.png");
        registerRegion("bullet_boss", "pelurukematian.png");
        registerRegion("bullet_boss1", "tray_mbg_asli.png");
        registerRegion("EXP", "EXP.png");
    }
    // Masukkan method ini ke dalam class AssetManager:
    // Masukkan method ini ke dalam class AssetManager:
    public void initHUD() {
        // 1. Potong score_and_timer.png (11 karakter horizontal: 0-9 dan ':')
        Texture timerTex = loadTexture("score_and_timer.png");
        if (timerTex != null) {
            int totalW = timerTex.getWidth();
            int h = timerTex.getHeight();
            for (int i = 0; i < 11; i++) {
                int x = i * totalW / 11;
                int nextX = (i + 1) * totalW / 11;
                int w = nextX - x;
                String key = (i < 10) ? ("digit_" + i) : "digit_colon";
                registerRegion(key, new TextureRegion(timerTex, x, 0, w, h));
            }
        }

        // 2. Potong player_hp.png (3 hati horizontal: Full, Half, Empty)
        Texture heartsTex = loadTexture("player_hp.png");
        if (heartsTex != null) {
            int totalW = heartsTex.getWidth();
            int h = heartsTex.getHeight();
            for (int i = 0; i < 3; i++) {
                int x = i * totalW / 3;
                int nextX = (i + 1) * totalW / 3;
                int w = nextX - x;
                String key = (i == 0) ? "heart_full" : (i == 1 ? "heart_half" : "heart_empty");
                registerRegion(key, new TextureRegion(heartsTex, x, 0, w, h));
            }
        }

        // 3. Potong boss_hp.png (Kiri: Frame, Kanan: Fill bar merah)
        Texture bossTex = loadTexture("boss_hp.png");
        if (bossTex != null) {
            int halfW = bossTex.getWidth() / 2;
            int h = bossTex.getHeight();
            registerRegion("boss_bar_frame", new TextureRegion(bossTex, 0, 0, halfW, h));
            registerRegion("boss_bar_fill", new TextureRegion(bossTex, halfW, 0, halfW, h));
        }

        // 4. Potong exp_progression.png (5 baris vertikal: 0%, 25%, 50%, 75%, 100%)
        Texture expTex = loadTexture("exp_progression.png");
        if (expTex != null) {
            int totalH = expTex.getHeight();
            int w = expTex.getWidth();
            for (int i = 0; i < 5; i++) {
                int y = i * totalH / 5;
                int nextY = (i + 1) * totalH / 5;
                int h = nextY - y;
                registerRegion("exp_stage_" + i, new TextureRegion(expTex, 0, y, w, h));
            }
        }
    }

    public void dispose() {
        for (Texture texture : textureMap.values()) {
            if (texture != null) {
                texture.dispose();
            }
        }

        textureMap.clear();
        textureRegionMap.clear();
        animationMap.clear();
    }
}
