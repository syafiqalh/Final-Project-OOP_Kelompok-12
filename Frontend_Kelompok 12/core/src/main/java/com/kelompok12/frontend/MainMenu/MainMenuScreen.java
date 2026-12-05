package com.kelompok12.frontend.MainMenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.kelompok12.frontend.Main;
import com.kelompok12.frontend.core.GameViewport;

public class MainMenuScreen implements Screen {
    private final Main game;
    private final Stage stage;
    private final Skin skin;
    private final Texture buttonTexture;
    private final Texture buttonHoverTexture;
    private final Runnable onPlayClicked;
    private final Runnable onLeaderboardClicked;
    private final Runnable onExitClicked;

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

        table.add(playButton).padBottom(20).width(240).height(50);
        table.row();
        table.add(leaderboardButton).padBottom(20).width(240).height(50);
        table.row();
        table.add(exitButton).width(240).height(50);

        table.center();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.12f, 0.12f, 0.18f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(Math.min(delta, 1 / 30f));
        stage.draw();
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
        buttonTexture.dispose();
        buttonHoverTexture.dispose();
    }
}
