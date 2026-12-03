package com.kelompok12.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.kelompok12.frontend.commands.Command;
import com.kelompok12.frontend.commands.InputHandler;
import com.kelompok12.frontend.commands.ShootCommand;
import com.kelompok12.frontend.MainMenu.MainMenuScreen;
import com.kelompok12.frontend.objects.GameObject;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.objects.entities.Boss;
import com.kelompok12.frontend.objects.entities.Enemy;
import com.kelompok12.frontend.observers.EventBus;
import com.kelompok12.frontend.projectiles.Projectile;
import com.kelompok12.frontend.systems.AssetManager;
import com.kelompok12.frontend.systems.CollisionReferee;
import com.kelompok12.frontend.systems.EntityFactory;
import com.kelompok12.frontend.systems.ProjectileManager;
import com.kelompok12.frontend.ui.GameHUD;
import com.kelompok12.frontend.ui.OverlayModal;
import com.kelompok12.frontend.systems.AudioManager;
import com.kelompok12.frontend.systems.WaveDirector;
import com.kelompok12.frontend.upgrades.UpgradeType;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private CollisionReferee collisionReferee;
    private ProjectileManager projectileManager;
    private InputHandler inputHandler;
    private MainMenuScreen mainMenuScreen;
    private GameHUD gameHUD;
    // Upgrade selection modal shown when player levels up
    private OverlayModal upgradeModal;
    private WaveDirector waveDirector;

    private List<GameObject> entities;
    private Player player;
    private List<Enemy> enemies;
    private Boss boss;

    private boolean inMenu = false;
    private float gameTimer = 300f; // 5 Menit
    private int score = 0;
    private int currentWave = 1;
    private int currentLevel = 1;
    private boolean bossBgmPlayed = false;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        // Inisialisasi AssetManager (termasuk HUD PNG transparan)
        AssetManager.getInstance().init();
        AssetManager.getInstance().initHUD();

        collisionReferee = new CollisionReferee();
        projectileManager = new ProjectileManager();
        inputHandler = new InputHandler();

        entities = new ArrayList<>();
        projectileManager.setEntities(entities);

        // Inisialisasi GameHUD
        gameHUD = new GameHUD();
        // Initialize level-up upgrade overlay
        upgradeModal = new OverlayModal();

        // Pembuatan Objek via EntityFactory
        player = EntityFactory.createPlayer(160f, 220f);
        entities.add(player);

        enemies = new ArrayList<>();
        waveDirector = new WaveDirector(player, entities, enemies, projectileManager);

        EventBus.notifyPlayerHp(player.getHp(), player.getMaxHp());
        EventBus.notifyScore(score);
        EventBus.notifyTimer(gameTimer);
        EventBus.notifyWave(currentWave, 5);
        EventBus.notifyExp(player.getExp(), 100, currentLevel);

        if (inMenu) {
            mainMenuScreen = new MainMenuScreen(this);
        } else {
            Gdx.input.setInputProcessor(null);
        }
        AudioManager.getInstance().loadBgm("backsound", "backsound.mp3");
        AudioManager.getInstance().loadBgm("boss_bgm", "oke gas oke gas.mp3");
        //sfx
        AudioManager.getInstance().loadSfx("shoot", "player_shoot.mp3");
        AudioManager.getInstance().loadSfx("hit", "enemy_hit.mp3");

        AudioManager.getInstance().playBgm("backsound");

    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        // Pause gameplay updates while upgrade modal is open (can move into LevelUpState/WaveRunningState later)
        if (upgradeModal.isVisible()) {
            UpgradeType chosen = upgradeModal.handleClick(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            if (chosen != null) {
                chosen.apply(player);
                EventBus.notifyPlayerHp(player.getHp(), player.getMaxHp());
                upgradeModal.hide();
            }
        }
        else {
            // 1. Update Timer
            if (gameTimer > 0) {
                waveDirector.update(delta);
                gameTimer = waveDirector.getTimeRemaining();
                if (gameTimer <= 0) {
                    AudioManager.getInstance().stopBgm();
                } else if (!bossBgmPlayed && gameTimer <= 60f) {
                    AudioManager.getInstance().playBgm("boss_bgm");
                    bossBgmPlayed = true;
                }
            }

            // 2. Input Pemain
            List<Command> commands = inputHandler.handleInput(delta);
            for (Command command : commands) {
                command.execute(player, projectileManager);
            }

            // Jika tidak bergerak, set animasi idle
            if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.S)
                || Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.D)) {
                player.updateAnimationState(delta, true);
            } else {
                player.updateAnimationState(delta, false);
            }

            if (player.isActive() && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                new ShootCommand().execute(player, projectileManager);
            }

            // 3. Update Proyektil & Entitas
            projectileManager.update(delta, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

            for (Projectile p : projectileManager.getActivePlayerProjectiles()) {
                if (!entities.contains(p)) entities.add(p);
            }
            for (Projectile p : projectileManager.getActiveEnemyProjectiles()) {
                if (!entities.contains(p)) entities.add(p);
            }

            for (int i = 0; i < entities.size(); i++) {
                GameObject obj = entities.get(i);
                if (obj.isActive() && !(obj instanceof Projectile)) {
                    obj.update(delta);
                }
            }

            // ================= 4. CEK TABRAKAN & SINKRONISASI EXP/HP =================
            collisionReferee.resolveCollisions(entities);
            EventBus.notifyPlayerHp(player.getHp(), player.getMaxHp());
            boss = waveDirector.getActiveBoss();
            if (boss != null) EventBus.notifyBossHp(boss.getHp(), boss.getMaxHP(), 1);

            // LOGIKA PERHITUNGAN LEVEL & NOTIFIKASI EXP KE GAMEHUD
            int maxExpForLevel = currentLevel * 50; // Setiap level butuh 50 EXP
            if (player.getExp() >= maxExpForLevel) {
                player.setExp(player.getExp() - maxExpForLevel);
                currentLevel++;
                // Show 3 random upgrade cards filtered by player level and unique upgrades
                upgradeModal.showUpgrades(UpgradeType.getRandomOptions(player, currentLevel, 3));
            }
            // Kirim notifikasi EXP yang diperbarui ke GameHUD setiap frame
            EventBus.notifyExp(player.getExp(), maxExpForLevel, currentLevel);

            // 5. Pembersihan Entitas Mati
            Iterator<GameObject> iterator = entities.iterator();
            while (iterator.hasNext()) {
                GameObject obj = iterator.next();
                if (!obj.isActive() || isOutOfBounds(obj)) {
                    if (obj instanceof Enemy) {
                        enemies.remove(obj);
                        score += 100;
                        EventBus.notifyScore(score);
                    }
                    if (obj instanceof Projectile) {
                        obj.destroy();
                    }
                    iterator.remove();
                }
            }
        }

        // 6. Bersihkan Layar
        ScreenUtils.clear(0.12f, 0.13f, 0.16f, 1f);

        batch.begin();
        TextureRegion mapRegion = AssetManager.getInstance().getTextureRegion("map");
        if (mapRegion != null) {
            batch.draw(mapRegion, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        for (GameObject obj : entities) {
            if (obj.isActive() && !(obj instanceof Projectile)) {
                if (obj.getSprite() != null || obj.getAnimation() != null) {
                    obj.render(batch); // Sekarang Player, Buzzer, dan Satgas dirender dengan sprite!
                }
            }
        }
        projectileManager.render(batch);
        batch.end();

        // Fallback ShapeRenderer khusus untuk objek tanpa sprite (seperti EXP hijau kotak)
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (GameObject obj : entities) {
            if (obj.isActive() && !(obj instanceof Projectile)) {
                if (obj.getSprite() == null && obj.getAnimation() == null) {
                    obj.render(shapeRenderer);
                }
            }
        }
        shapeRenderer.end();

        // 8. RENDER HUD PALING DEPAN
        gameHUD.render(delta);

        // 9. Render upgrade modal on top while paused for level up
        if (upgradeModal.isVisible()) {
            upgradeModal.render(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
    }

    private boolean isOutOfBounds(GameObject obj) {
        if (!(obj instanceof Projectile)) return false;
        float margin = 100f;
        return obj.getX() < -margin
            || obj.getX() > Gdx.graphics.getWidth() + margin
            || obj.getY() < -margin
            || obj.getY() > Gdx.graphics.getHeight() + margin;
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        gameHUD.dispose();
        // Clean up upgrade modal graphics resources
        upgradeModal.dispose();
        AssetManager.getInstance().dispose();
        if (mainMenuScreen != null) {
            mainMenuScreen.dispose();
        }
        AudioManager.getInstance().dispose();
    }
}
