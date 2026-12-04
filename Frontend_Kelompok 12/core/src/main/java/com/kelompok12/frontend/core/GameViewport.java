package com.kelompok12.frontend.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;


public final class GameViewport {
    public static final float WORLD_WIDTH = 640f;
    public static final float WORLD_HEIGHT = 480f;

    private static final OrthographicCamera camera = new OrthographicCamera();
    private static final FitViewport viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
    private static final Vector2 tmp = new Vector2();

    private GameViewport() { }

    public static void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public static void apply() {
        viewport.apply(true);
    }

    public static Matrix4 combined() {
        return camera.combined;
    }

    public static float mouseX() {
        tmp.set(Gdx.input.getX(), Gdx.input.getY());
        return viewport.unproject(tmp).x;
    }

    public static float mouseY() {
        tmp.set(Gdx.input.getX(), Gdx.input.getY());
        return viewport.unproject(tmp).y;
    }
}
