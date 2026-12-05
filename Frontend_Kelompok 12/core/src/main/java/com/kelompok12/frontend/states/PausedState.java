package com.kelompok12.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import com.kelompok12.frontend.core.GameViewport;
import com.kelompok12.frontend.systems.StageFacade;

public class PausedState implements GameState {
    private final StageFacade stage;
    private final Runnable onExitToMenu;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont font;

    public PausedState(StageFacade stage) {
        this(stage, null);
    }

    public PausedState(StageFacade stage, Runnable onExitToMenu) {
        this.stage = stage;
        this.onExitToMenu = onExitToMenu;
    }

    @Override
    public void update(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            stage.changeState(stage.getWaveRunningState());
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            if (onExitToMenu != null) {
                onExitToMenu.run();
                return;
            }
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            float mouseX = GameViewport.mouseX();
            float mouseY = GameViewport.mouseY();

            if (getResumeBounds().contains(mouseX, mouseY)) {
                stage.changeState(stage.getWaveRunningState());
            } else if (onExitToMenu != null && getMenuBounds().contains(mouseX, mouseY)) {
                onExitToMenu.run();
            }
        }
    }

    @Override
    public void renderOverlay(float screenWidth, float screenHeight) {
        initRenderers();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(GameViewport.combined());
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0f, 0f, 0f, 0.58f);
        shapeRenderer.rect(0f, 0f, screenWidth, screenHeight);

        float panelWidth = 320f;
        float panelHeight = 230f;
        float panelX = (screenWidth - panelWidth) / 2f;
        float panelY = (screenHeight - panelHeight) / 2f;

        shapeRenderer.setColor(0.08f, 0.08f, 0.12f, 0.96f);
        shapeRenderer.rect(panelX, panelY, panelWidth, panelHeight);

        drawButton(getResumeBounds());
        drawButton(getMenuBounds());

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(GameViewport.combined());
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(
            batch,
            "PAUSED",
            panelX,
            panelY + panelHeight - 28f,
            panelWidth,
            Align.center,
            false
        );
        font.draw(
            batch,
            "ESC = Resume   |   M = Main Menu",
            panelX,
            panelY + 24f,
            panelWidth,
            Align.center,
            false
        );
        drawButtonText(getResumeBounds(), "RESUME");
        drawButtonText(getMenuBounds(), "MAIN MENU");
        batch.end();
    }

    private void initRenderers() {
        if (shapeRenderer == null) {
            shapeRenderer = new ShapeRenderer();
        }
        if (batch == null) {
            batch = new SpriteBatch();
        }
        if (font == null) {
            font = new BitmapFont();
        }
    }

    private Rectangle getResumeBounds() {
        float width = 220f;
        float height = 48f;
        float x = (GameViewport.WORLD_WIDTH - width) / 2f;
        float y = GameViewport.WORLD_HEIGHT / 2f + 10f;
        return new Rectangle(x, y, width, height);
    }

    private Rectangle getMenuBounds() {
        float width = 220f;
        float height = 48f;
        float x = (GameViewport.WORLD_WIDTH - width) / 2f;
        float y = GameViewport.WORLD_HEIGHT / 2f - 50f;
        return new Rectangle(x, y, width, height);
    }

    private void drawButton(Rectangle bounds) {
        float mouseX = GameViewport.mouseX();
        float mouseY = GameViewport.mouseY();

        shapeRenderer.setColor(
            bounds.contains(mouseX, mouseY)
                ? new Color(0.30f, 0.36f, 0.48f, 1f)
                : new Color(0.20f, 0.23f, 0.31f, 1f)
        );
        shapeRenderer.rect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    private void drawButtonText(Rectangle bounds, String label) {
        font.setColor(Color.WHITE);
        font.draw(
            batch,
            label,
            bounds.x,
            bounds.y + bounds.height - 16f,
            bounds.width,
            Align.center,
            false
        );
    }

    public void dispose() {
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
        if (batch != null) {
            batch.dispose();
        }
        if (font != null) {
            font.dispose();
        }
    }
}
