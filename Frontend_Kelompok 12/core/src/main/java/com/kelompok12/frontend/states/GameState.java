package com.kelompok12.frontend.states;


public interface GameState {
    void update(float delta);

    default void renderOverlay(float screenWidth, float screenHeight) { }
}
