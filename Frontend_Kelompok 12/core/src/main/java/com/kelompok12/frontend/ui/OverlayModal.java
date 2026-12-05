package com.kelompok12.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import com.kelompok12.frontend.upgrades.UpgradeType;
import com.kelompok12.frontend.core.GameViewport;

import java.util.ArrayList;
import java.util.List;

// Simple asset-free upgrade selection overlay; adjust layout/color settings below to restyle easily
public class OverlayModal {
    // Card layout & styling (change these values to resize, reposition, or recolor cards)
    private float cardWidth = 170f;
    private float cardHeight = 160f;
    private float cardSpacing = 20f;
    private float borderSize = 3f;

    private Color backdropColor = new Color(0f, 0f, 0f, 0.65f);
    private Color cardColor = new Color(0.22f, 0.24f, 0.28f, 1f);
    private Color cardHoverColor = new Color(0.32f, 0.35f, 0.42f, 1f);
    private Color cardBorderColor = new Color(0.75f, 0.78f, 0.85f, 1f);
    private Color titleColor = Color.GOLD;
    private Color textColor = Color.WHITE;
    private Color hintColor = Color.LIGHT_GRAY;

    private boolean visible = false;
    private List<UpgradeType> options = new ArrayList<>();

    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont font;

    // Lazy initialization keeps OverlayModal safe to instantiate/test without an OpenGL context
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


    public void showUpgrades(List<UpgradeType> upgradeOptions) {
        options.clear();
        if (upgradeOptions != null) {
            for (UpgradeType option : upgradeOptions) {
                if (option != null) {
                    options.add(option);
                }
            }
        }
        visible = !options.isEmpty();
    }

    public void hide() {
        visible = false;
        options.clear();
    }

    public boolean isVisible() {
        return visible;
    }

    public Rectangle getCardBounds(int index, float screenWidth, float screenHeight) {
        if (index < 0 || index >= options.size()) {
            return null;
        }
        int count = options.size();
        float totalWidth = count * cardWidth + (count - 1) * cardSpacing;
        float startX = (screenWidth - totalWidth) / 2f;
        float cardX = startX + index * (cardWidth + cardSpacing);
        float cardY = (screenHeight - cardHeight) / 2f;
        return new Rectangle(cardX, cardY, cardWidth, cardHeight);
    }

    public UpgradeType selectAt(float mouseX, float mouseY, float screenWidth, float screenHeight) {
        if (!visible) {
            return null;
        }
        for (int i = 0; i < options.size(); i++) {
            Rectangle bounds = getCardBounds(i, screenWidth, screenHeight);
            if (bounds != null && bounds.contains(mouseX, mouseY)) {
                return options.get(i);
            }
        }
        return null;
    }

    public UpgradeType handleClick(float screenWidth, float screenHeight) {
        if (!visible || Gdx.input == null) {
            return null;
        }
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            float mouseX = GameViewport.mouseX();
            float mouseY = GameViewport.mouseY();
            return selectAt(mouseX, mouseY, screenWidth, screenHeight);
        }
        return null;
    }

    public void render(float screenWidth, float screenHeight) {
        if (!visible) {
            return;
        }
        initRenderers();
        shapeRenderer.setProjectionMatrix(GameViewport.combined());
        batch.setProjectionMatrix(GameViewport.combined());

        float mouseX = -1f;
        float mouseY = -1f;
        if (Gdx.input != null) {
            mouseX = GameViewport.mouseX();
            mouseY = GameViewport.mouseY();
        }

        // Enable blending so backdropColor dims the paused arena underneath
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(backdropColor);
        shapeRenderer.rect(0f, 0f, screenWidth, screenHeight);

        for (int i = 0; i < options.size(); i++) {
            Rectangle card = getCardBounds(i, screenWidth, screenHeight);
            shapeRenderer.setColor(cardBorderColor);
            shapeRenderer.rect(card.x, card.y, card.width, card.height);

            if (card.contains(mouseX, mouseY)) {
                shapeRenderer.setColor(cardHoverColor);
            } else {
                shapeRenderer.setColor(cardColor);
            }
            shapeRenderer.rect(
                card.x + borderSize,
                card.y + borderSize,
                card.width - borderSize * 2f,
                card.height - borderSize * 2f
            );
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        font.setColor(titleColor);
        float headerY = (screenHeight + cardHeight) / 2f + 40f;
        font.draw(batch, "LEVEL UP! Choose an Upgrade", 0f, headerY, screenWidth, Align.center, false);

        for (int i = 0; i < options.size(); i++) {
            UpgradeType option = options.get(i);
            Rectangle card = getCardBounds(i, screenWidth, screenHeight);

            font.setColor(titleColor);
            font.draw(batch, option.getDisplayName(), card.x + 10f, card.y + card.height - 22f,
                card.width - 20f, Align.center, true);

            font.setColor(textColor);
            font.draw(batch, option.getDescription(), card.x + 12f, card.y + card.height - 58f,
                card.width - 24f, Align.center, true);

            font.setColor(hintColor);
            font.draw(batch, "[ Click ]", card.x + 10f, card.y + 24f,
                card.width - 20f, Align.center, false);
        }

        font.setColor(Color.WHITE);
        batch.end();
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
