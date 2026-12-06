package com.kelompok12.frontend.MainMenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.kelompok12.frontend.Main;
import com.kelompok12.frontend.core.GameViewport;
import com.kelompok12.frontend.systems.AudioManager;

import java.util.ArrayList;
import java.util.List;

public class MainMenuScreen implements Screen {
    private final Main game;
    private final Stage stage;
    private final Skin skin;
    private final Texture buttonTexture;
    private final Texture buttonHoverTexture;
    private final Runnable onPlayClicked;
    private final Runnable onLeaderboardClicked;
    private final Runnable onExitClicked;
    private boolean showingLeaderboard = false;
    private List<String> leaderboardLines = new ArrayList<>();
    private ShapeRenderer menuShapeRenderer;
    private SpriteBatch menuBatch;
    private final SpriteBatch batch = new SpriteBatch();
    private final MenuBackground bg;

    public Stage getStage() {
        return stage;
    }

    public MainMenuScreen(final Main game) {
        this(game,
            () -> System.out.println("Tombol Play diklik!"),
            () -> System.out.println("Tombol Leaderboard diklik!"),
            () -> Gdx.app.exit());
    }

    public MainMenuScreen(final Main game, Runnable onPlayClicked, Runnable onLeaderboardClicked) {
        this(game, onPlayClicked, onLeaderboardClicked, () -> Gdx.app.exit());
    }

    public MainMenuScreen(final Main game, Runnable onPlayClicked,
                          Runnable onLeaderboardClicked, Runnable onExitClicked) {
        this.game = game;
        this.onPlayClicked = onPlayClicked;
        this.onLeaderboardClicked = onLeaderboardClicked;
        this.onExitClicked = onExitClicked;

        stage = new Stage(new FitViewport(
            GameViewport.WORLD_WIDTH,
            GameViewport.WORLD_HEIGHT
        ));

        bg = new MenuBackground();

        skin = new Skin();
        skin.add("default", new BitmapFont());

        Pixmap upPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        upPixmap.setColor(new Color(0.25f, 0.25f, 0.35f, 1f));
        upPixmap.fill();
        buttonTexture = new Texture(upPixmap);
        upPixmap.dispose();

        Pixmap hoverPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        hoverPixmap.setColor(new Color(0.35f, 0.45f, 0.65f, 1f));
        hoverPixmap.fill();
        buttonHoverTexture = new Texture(hoverPixmap);
        hoverPixmap.dispose();

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = skin.getFont("default");
        textButtonStyle.fontColor = Color.WHITE;
        textButtonStyle.up = new TextureRegionDrawable(buttonTexture);
        textButtonStyle.over = new TextureRegionDrawable(buttonHoverTexture);
        textButtonStyle.down = new TextureRegionDrawable(buttonHoverTexture);
        skin.add("default", textButtonStyle);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        TextButton playButton = new TextButton("PLAY GAME", skin);
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (onPlayClicked != null) {
                    onPlayClicked.run();
                }
            }
        });

        TextButton leaderboardButton = new TextButton("TOP 5 LEADERBOARD", skin);
        leaderboardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (onLeaderboardClicked != null) {
                    onLeaderboardClicked.run();
                }
            }
        });

        TextButton exitButton = new TextButton("EXIT", skin);
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (onExitClicked != null) {
                    onExitClicked.run();
                }
            }
        });

        addUiSounds(playButton);
        addUiSounds(leaderboardButton);
        addUiSounds(exitButton);
        table.add(playButton).padBottom(20).width(240).height(50);
        table.row();
        table.add(leaderboardButton).padBottom(20).width(240).height(50);
        table.row();
        table.add(exitButton).width(240).height(50);

        table.center();
    }

    private void addUiSounds(TextButton button) {
        button.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, com.badlogic.gdx.scenes.scene2d.Actor fromActor) {
                super.enter(event, x, y, pointer, fromActor);
                if (pointer == -1) { // hanya hover mouse, bukan sentuhan
                    AudioManager.getInstance().playSfx("ui_hover");
                }
            }
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSfx("ui_click");
            }
        });
    }

    private void initOverlayRenderers() {
        if (menuShapeRenderer == null) {
            menuShapeRenderer = new ShapeRenderer();
        }
        if (menuBatch == null) {
            menuBatch = new SpriteBatch();
        }
    }

    private void renderLeaderboardOverlay() {
        initOverlayRenderers();
        stage.getViewport().apply();

        float w = stage.getViewport().getWorldWidth();
        float h = stage.getViewport().getWorldHeight();
        float panelW = 420f;
        float panelH = 260f;
        float panelX = (w - panelW) / 2f;
        float panelY = (h - panelH) / 2f;

        menuShapeRenderer.setProjectionMatrix(stage.getCamera().combined);
        menuBatch.setProjectionMatrix(stage.getCamera().combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        menuShapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        menuShapeRenderer.setColor(0f, 0f, 0f, 0.7f);
        menuShapeRenderer.rect(0f, 0f, w, h);

        menuShapeRenderer.setColor(0.18f, 0.20f, 0.28f, 1f);
        menuShapeRenderer.rect(panelX, panelY, panelW, panelH);
        menuShapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        BitmapFont font = skin.getFont("default");
        menuBatch.begin();
        font.setColor(Color.GOLD);
        font.draw(menuBatch, "TOP 5 LEADERBOARD", panelX, panelY + panelH - 20f, panelW, Align.center, false);

        font.setColor(Color.WHITE);
        float lineY = panelY + panelH - 60f;
        for (String line : leaderboardLines) {
            font.draw(menuBatch, line, panelX + 20f, lineY, panelW - 40f, Align.left, true);
            lineY -= 28f;
        }

        font.setColor(Color.LIGHT_GRAY);
        font.draw(menuBatch, "[Tekan ESC untuk menutup]", panelX, panelY + 24f, panelW, Align.center, false);
        font.setColor(Color.WHITE);
        menuBatch.end();
    }

    public void showLeaderboardLoading() {
        showingLeaderboard = true;
        leaderboardLines.clear();
        leaderboardLines.add("Memuat Top 5...");
    }

    public void setLeaderboardEntries(List<String> lines) {
        showingLeaderboard = true;
        leaderboardLines.clear();
        if (lines == null || lines.isEmpty()) {
            leaderboardLines.add("Belum ada data skor.");
        } else {
            leaderboardLines.addAll(lines);
        }
    }

    public void hideLeaderboard() {
        showingLeaderboard = false;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        AudioManager audio = AudioManager.getInstance();
        audio.loadBgm("menu_bgm", "MainMenu.mp3");
        audio.playBgm("menu_bgm");
        AudioManager.getInstance().loadSfx("ui_hover", "ui_hover.mp3");
        AudioManager.getInstance().loadSfx("ui_click", "ui_click.mp3");
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        initOverlayRenderers();
        stage.getViewport().apply();
        menuBatch.setProjectionMatrix(stage.getCamera().combined);

        float d = Math.min(delta, 1 / 30f);
        bg.update(d);
        menuBatch.begin();
        bg.render(menuBatch,
            stage.getViewport().getWorldWidth(),
            stage.getViewport().getWorldHeight());
        menuBatch.end();

        stage.act(d);
        stage.draw();
        if (showingLeaderboard) {
            renderLeaderboardOverlay();
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.ESCAPE)) {
                hideLeaderboard();
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        bg.dispose();
        batch.dispose();
        buttonTexture.dispose();
        buttonHoverTexture.dispose();
        if (menuShapeRenderer != null) {
            menuShapeRenderer.dispose();
        }
        if (menuBatch != null) {
            menuBatch.dispose();
        }
    }
}
