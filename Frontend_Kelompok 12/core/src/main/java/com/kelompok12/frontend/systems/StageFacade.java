package com.kelompok12.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.kelompok12.frontend.commands.Command;
import com.kelompok12.frontend.commands.InputHandler;
import com.kelompok12.frontend.commands.ShootCommand;
import com.kelompok12.frontend.objects.GameObject;
import com.kelompok12.frontend.objects.entities.Boss;
import com.kelompok12.frontend.objects.entities.Enemy;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.objects.strategies.MultiShotStrategy;
import com.kelompok12.frontend.observers.EventBus;
import com.kelompok12.frontend.projectiles.Projectile;
import com.kelompok12.frontend.states.GameState;
import com.kelompok12.frontend.states.LevelUpState;
import com.kelompok12.frontend.states.PausedState;
import com.kelompok12.frontend.states.WaveRunningState;
import com.kelompok12.frontend.ui.GameHUD;
import com.kelompok12.frontend.ui.OverlayModal;
import com.kelompok12.frontend.upgrades.UpgradeType;
import com.kelompok12.frontend.core.GameViewport;
import com.kelompok12.frontend.states.GameOverState;
import com.kelompok12.frontend.states.VictoryState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;



public class StageFacade {
    private static final int MAX_WAVE = 5;
    private static final int EXP_PER_LEVEL = 50;
    private static final int UPGRADE_CHOICES = 3;
    private static final int SCORE_PER_ENEMY = 100;
    private static final float OUT_OF_BOUNDS_MARGIN = 100f;

    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final CollisionReferee collisionReferee;
    private final ProjectileManager projectileManager;
    private final InputHandler inputHandler;
    private final WaveDirector waveDirector;
    private final GameHUD gameHUD;
    private final OverlayModal upgradeModal;


    // Dunia game
    private final List<GameObject> entities = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final Player player;

    // Status
    private int score = 0;
    private int currentLevel = 1;
    private boolean bossBgmPlayed = false;

    // State Pattern
    private final GameState waveRunningState;
    private final GameState levelUpState;
    private final GameState pausedState;
    private final VictoryState victoryState;
    private final GameOverState gameOverState;
    private GameState currentState;

    public StageFacade() {
        this(null, null, null, null);
    }

    public StageFacade(Runnable onExitToMenu) {
        this(onExitToMenu, null, null, onExitToMenu);
    }

    public StageFacade(
        Runnable onExitToMenu,
        Runnable onRestart,
        Runnable onVictorySubmit,
        Runnable onExitFromGameOver
    ) {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        AssetManager.getInstance().init();
        AssetManager.getInstance().initHUD();

        collisionReferee = new CollisionReferee();
        projectileManager = new ProjectileManager();
        inputHandler = new InputHandler();
        projectileManager.setEntities(entities);

        // HUD (Observer) harus dibuat sebelum event pertama dikirim
        gameHUD = new GameHUD();
        upgradeModal = new OverlayModal();

        player = EntityFactory.createPlayer(160f, 220f);
        entities.add(player);
        waveDirector = new WaveDirector(player, entities, enemies, projectileManager);

        EventBus.notifyPlayerHp(player.getHp(), player.getMaxHp());
        EventBus.notifyScore(score);
        EventBus.notifyWave(waveDirector.getCurrentWave(), MAX_WAVE);
        EventBus.notifyExp(player.getExp(), currentLevel * EXP_PER_LEVEL, currentLevel);

        initAudio();

        waveRunningState = new WaveRunningState(this);
        levelUpState = new LevelUpState(this);
        pausedState = new PausedState(this, onExitToMenu);
        victoryState = new VictoryState(this, onVictorySubmit, onRestart);
        gameOverState = new GameOverState(this, onRestart, onExitFromGameOver);
        currentState = waveRunningState;
    }

    private void initAudio() {
        AudioManager audio = AudioManager.getInstance();
        audio.loadBgm("backsound", "backsound.mp3");
        audio.loadBgm("boss_bgm", "Street_Boss_Fight.mp3");
        audio.loadSfx("shoot", "player_shoot.mp3");
        audio.loadSfx("hit", "enemy_hit.mp3");
        AudioManager.getInstance().loadSfx("exp_pickup", "exp_pickup.mp3");
        AudioManager.getInstance().loadSfx("level_up", "level_up.mp3");
        AudioManager.getInstance().loadSfx("enemy_melee", "enemy_melee.mp3");
        AudioManager.getInstance().loadSfx("enemy_ranged", "enemy_ranged.mp3");
        audio.loadSfx("dash", "dash.mp3");
        audio.loadSfx("boss_attack", "boss_attack.mp3");
        audio.loadSfx("boss_phase", "boss_phase.mp3");
        audio.loadSfx("victory", "victory.mp3");
        audio.loadSfx("game_over", "game_over.mp3");
        audio.playBgm("backsound");
    }

    // ===================== API publik (Facade) =====================

    public void update(float delta) {
        currentState.update(delta);
    }

    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 1f);   // area letterbox jadi hitam
        GameViewport.apply();

        batch.setProjectionMatrix(GameViewport.combined());
        shapeRenderer.setProjectionMatrix(GameViewport.combined());

        batch.begin();
        TextureRegion map = AssetManager.getInstance().getTextureRegion("map");
        if (map != null) {
            batch.draw(map, 0, 0, GameViewport.WORLD_WIDTH, GameViewport.WORLD_HEIGHT);
        }
        for (GameObject obj : entities) {
            if (obj.isActive() && !(obj instanceof Projectile)
                && (obj.getSprite() != null || obj.getAnimation() != null)) {
                obj.render(batch);
            }
        }
        projectileManager.render(batch);
        batch.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (GameObject obj : entities) {
            if (obj.isActive() && !(obj instanceof Projectile)
                && obj.getSprite() == null && obj.getAnimation() == null) {
                obj.render(shapeRenderer);
            }
        }
        shapeRenderer.end();

        // gambar lingkaran tanda area AOE
        if (!CollisionReferee.aoeEffects.isEmpty()) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(Color.YELLOW);
            for (int i = CollisionReferee.aoeEffects.size() - 1; i >= 0; i--) {
                float[] fx = CollisionReferee.aoeEffects.get(i);
                shapeRenderer.circle(fx[0], fx[1], 80f);
                fx[2] -= delta;
                if (fx[2] <= 0f) {
                    CollisionReferee.aoeEffects.remove(i);
                }
            }
            shapeRenderer.end();
        }

        gameHUD.render(delta);
        currentState.renderOverlay(GameViewport.WORLD_WIDTH, GameViewport.WORLD_HEIGHT);
    }

    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        gameHUD.dispose();
        upgradeModal.dispose();
        if (pausedState instanceof PausedState paused) {
            paused.dispose();
        }
        victoryState.dispose();
        gameOverState.dispose();
        AssetManager.getInstance().dispose();
        AudioManager.getInstance().dispose();
    }

    // ===================== API untuk GameState =====================

    public void changeState(GameState next) {
        this.currentState = next;
    }

    public GameState getWaveRunningState() { return waveRunningState; }
    public GameState getLevelUpState()     { return levelUpState; }
    public GameState getPausedState()      { return pausedState; }
    public int getScore() { return score; }
    public int getCurrentWave() { return waveDirector.getCurrentWave(); }
    public float getTimeRemaining() { return waveDirector.getTimeRemaining(); }

    public void resumeAudio() {
        AudioManager audio = AudioManager.getInstance();
        if (waveDirector.isTimeUp()) {
            audio.stopBgm();
            return;
        }

        Boss boss = waveDirector.getActiveBoss();
        audio.playBgm(boss != null && boss.isAlive() ? "boss_bgm" : "backsound");
    }

    public boolean isBossDefeated() {
        Boss boss = waveDirector.getActiveBoss();
        return boss != null && !boss.isAlive();
    }
    public boolean isPlayerDead() {
        return !player.isAlive();
    }

    public boolean isTimeUp() {
        return waveDirector.isTimeUp();
    }

    public void triggerVictory() {
        AudioManager audio = AudioManager.getInstance();
        audio.stopBgm();
        audio.playSfx("victory");
        changeState(victoryState);
    }

    public void triggerGameOver(String reason) {
        AudioManager audio = AudioManager.getInstance();
        audio.stopBgm();
        audio.playSfx("game_over");
        gameOverState.setReason(reason);
        changeState(gameOverState);
    }

    public boolean gameOver() {
        return isBossDefeated() || isPlayerDead() || isTimeUp();
    }

    /** Satu langkah game loop: timer/wave, input, proyektil, update entitas, tabrakan, cleanup. */
    public void runSimulation(float delta) {
        updateWaveAndMusic(delta);
        handlePlayerInput(delta);
        updateEntities(delta);

        collisionReferee.resolveCollisions(entities);
        EventBus.notifyPlayerHp(player.getHp(), player.getMaxHp());

        Boss boss = waveDirector.getActiveBoss();
        if (boss != null) {
            EventBus.notifyBossHp(boss.getHp(), boss.getMaxHP(), boss.getCurrentPhase());
        }

        cleanupEntities();
    }

    /** Cek EXP; jika naik level, tampilkan modal upgrade. @return true jika naik level. */
    public boolean tryLevelUp() {
        int maxExp = currentLevel * EXP_PER_LEVEL;
        boolean leveledUp = false;
        if (player.getExp() >= maxExp) {
            player.setExp(player.getExp() - maxExp);
            currentLevel++;
            AudioManager.getInstance().playSfx("level_up");
            upgradeModal.showUpgrades(
                UpgradeType.getRandomOptions(player, currentLevel, UPGRADE_CHOICES));
            leveledUp = true;
        }
        EventBus.notifyExp(player.getExp(), currentLevel * EXP_PER_LEVEL, currentLevel);
        return leveledUp;
    }

    /** @return true jika pemain sudah memilih upgrade (modal ditutup). */
    public boolean applyChosenUpgrade() {
        UpgradeType chosen = upgradeModal.handleClick(
            GameViewport.WORLD_WIDTH, GameViewport.WORLD_HEIGHT);
        if (chosen == null) {
            return false;
        }
        chosen.apply(player);
        EventBus.notifyPlayerHp(player.getHp(), player.getMaxHp());
        upgradeModal.hide();
        return true;
    }

    public void renderUpgradeModal(float screenWidth, float screenHeight) {
        if (upgradeModal.isVisible()) {
            upgradeModal.render(screenWidth, screenHeight);
        }
    }

    // ===================== Detail internal =====================

    private void updateWaveAndMusic(float delta) {
        if (waveDirector.isTimeUp()) {
            return;
        }
        waveDirector.update(delta);
        float timeLeft = waveDirector.getTimeRemaining();
        if (timeLeft <= 0f) {
            AudioManager.getInstance().stopBgm();
        } else if (!bossBgmPlayed && waveDirector.getActiveBoss() != null) {
            AudioManager.getInstance().playBgm("boss_bgm");
            bossBgmPlayed = true;
        }
    }

    private void handlePlayerInput(float delta) {
        List<Command> commands = inputHandler.handleInput(delta);
        for (Command command : commands) {
            command.execute(player, projectileManager);
        }

        boolean moving = Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.S)
            || Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.D);

        inputHandler.setEntities(entities);
        player.updateAnimationState(delta, moving);

        if (player.isActive() && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            new ShootCommand().execute(player, projectileManager);
        }
    }

    private void updateEntities(float delta) {
        projectileManager.update(delta, GameViewport.WORLD_WIDTH, GameViewport.WORLD_HEIGHT);

        for (Projectile p : projectileManager.getActivePlayerProjectiles()) {
            if (!entities.contains(p)) entities.add(p);
        }
        for (Projectile p : projectileManager.getActiveEnemyProjectiles()) {
            if (!entities.contains(p)) entities.add(p);
        }
        for (Projectile p : projectileManager.getActiveBossProjectiles()) {
            if (!entities.contains(p)) entities.add(p);
        }
        for (Projectile p : projectileManager.getActiveBoss1Projectiles()) {
            if (!entities.contains(p)) entities.add(p);
        }

        for (int i = 0; i < entities.size(); i++) {
            GameObject obj = entities.get(i);
            if (obj.isActive() && !(obj instanceof Projectile)) {
                obj.update(delta);
            }
        }
    }

    private void cleanupEntities() {
        Iterator<GameObject> it = entities.iterator();
        while (it.hasNext()) {
            GameObject obj = it.next();
            if (!obj.isActive() || isOutOfBounds(obj)) {
                if (obj instanceof Enemy) {
                    enemies.remove(obj);
                    score += SCORE_PER_ENEMY;
                    EventBus.notifyScore(score);
                }
                if (obj instanceof Projectile) {
                    obj.destroy();
                }
                it.remove();
            }
        }
    }

    private boolean isOutOfBounds(GameObject obj) {
        if (!(obj instanceof Projectile)) return false;
        return obj.getX() < -OUT_OF_BOUNDS_MARGIN
            || obj.getX() > GameViewport.WORLD_WIDTH + OUT_OF_BOUNDS_MARGIN
            || obj.getY() < -OUT_OF_BOUNDS_MARGIN
            || obj.getY() > GameViewport.WORLD_HEIGHT + OUT_OF_BOUNDS_MARGIN;
    }
}
