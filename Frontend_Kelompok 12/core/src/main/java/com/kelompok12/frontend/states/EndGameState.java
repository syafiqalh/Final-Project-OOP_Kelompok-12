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

public abstract class EndGameState implements GameState {
    protected final StageFacade stage;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont font;

    protected EndGameState(StageFacade stage) {
        this.stage = stage;
    }

    protected abstract String getTitle();
    protected abstract Color getTitleColor();
    protected abstract String getSubtitle();
    protected abstract String getPrimaryButtonLabel();
    protected abstract String getSecondaryButtonLabel();
    protected abstract String getShortcutHint();
    protected abstract void onPrimaryAction();
    protected abstract void onSecondaryAction();

    protected boolean isPrimaryKeyPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.R);
    }

    protected boolean isSecondaryKeyPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.M)
            || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
    }

    @Override
    public void update(float delta) {
        if (isPrimaryKeyPressed()) {
            onPrimaryAction();
            return;
        }
        if (isSecondaryKeyPressed()) {
            onSecondaryAction();
            return;
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            float mouseX = GameViewport.mouseX();
            float mouseY = GameViewport.mouseY();

            if (getPrimaryButtonBounds().contains(mouseX, mouseY)) {
                onPrimaryAction();
            } else if (getSecondaryButtonBounds().contains(mouseX, mouseY)) {
                onSecondaryAction();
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

        // Backdrop gelap semi-transparan
        shapeRenderer.setColor(0f, 0f, 0f, 0.70f);
        shapeRenderer.rect(0f, 0f, screenWidth, screenHeight);

        // Panel tengah
        float panelWidth = 380f;
        float panelHeight = 290f;
        float panelX = (screenWidth - panelWidth) / 2f;
        float panelY = (screenHeight - panelHeight) / 2f;

        shapeRenderer.setColor(0.08f, 0.09f, 0.14f, 0.96f);
        shapeRenderer.rect(panelX, panelY, panelWidth, panelHeight);

        drawButton(getPrimaryButtonBounds());
        drawButton(getSecondaryButtonBounds());

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(GameViewport.combined());
        batch.begin();

        // Judul (Victory / Game Over)
        font.getData().setScale(1.8f);
        font.setColor(getTitleColor());
        font.draw(batch, getTitle(), panelX, panelY + panelHeight - 28f, panelWidth, Align.center, false);

        // Subtitle & Statistik
        font.getData().setScale(1.0f);
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, getSubtitle(), panelX + 20f, panelY + panelHeight - 75f, panelWidth - 40f, Align.center, true);

        String stats = "Score: " + stage.getScore() + "   |   Wave: " + stage.getCurrentWave();
        font.setColor(Color.WHITE);
        font.draw(batch, stats, panelX + 20f, panelY + panelHeight - 115f, panelWidth - 40f, Align.center, false);

        // Label tombol
        drawButtonText(getPrimaryButtonBounds(), getPrimaryButtonLabel());
        drawButtonText(getSecondaryButtonBounds(), getSecondaryButtonLabel());

        // Hint keyboard
        font.setColor(Color.GRAY);
        font.draw(batch, getShortcutHint(), panelX, panelY + 22f, panelWidth, Align.center, false);

        font.setColor(Color.WHITE);
        batch.end();
    }

    private void initRenderers() {
        if (shapeRenderer == null) shapeRenderer = new ShapeRenderer();
        if (batch == null) batch = new SpriteBatch();
        if (font == null) font = new BitmapFont();
    }

    private Rectangle getPrimaryButtonBounds() {
        float width = 240f;
        float height = 44f;
        float x = (GameViewport.WORLD_WIDTH - width) / 2f;
        float y = GameViewport.WORLD_HEIGHT / 2f - 28f;
        return new Rectangle(x, y, width, height);
    }

    private Rectangle getSecondaryButtonBounds() {
        float width = 240f;
        float height = 44f;
        float x = (GameViewport.WORLD_WIDTH - width) / 2f;
        float y = GameViewport.WORLD_HEIGHT / 2f - 84f;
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
        font.draw(batch, label, bounds.x, bounds.y + bounds.height - 14f, bounds.width, Align.center, false);
    }

    public void dispose() {
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
    }
}
