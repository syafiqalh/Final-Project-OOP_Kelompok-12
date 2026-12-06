package com.kelompok12.frontend.commands;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import java.util.ArrayList;
import java.util.List;
import com.kelompok12.frontend.core.GameViewport;
import com.kelompok12.frontend.objects.GameObject;

public class InputHandler {

    private int keyShoot = Input.Buttons.LEFT;


    private final MoveCommand moveCommand = new MoveCommand(0f, 0f);
    private final ShootCommand shootCommand = new ShootCommand();
    private final DashCommand dashCommand = new DashCommand();
    private final VacuumCommand vacuumCommand = new VacuumCommand();
    private final List<Command> activeCommands = new ArrayList<>();

    public void setEntities(List<GameObject> entities) {
        vacuumCommand.setEntities(entities);
    }

    public List<Command> handleInput(float delta) {
        activeCommands.clear();
        if (Gdx.input == null) {
            return activeCommands;
        }


        float dx = 0f;
        float dy = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            dy += 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            dy -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            dx -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            dx += 1f;
        }

        if (dx != 0f && dy != 0f) { //biar arah gerak playernya kalau diagonal kecepatannya sama dengan kalau lurus
            float invSqrt2 = 0.70710678f;
            dx *= invSqrt2;
            dy *= invSqrt2;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.SHIFT_LEFT)) {
            dashCommand.set(dx, dy);
            activeCommands.add(dashCommand);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.X)) {
            activeCommands.add(vacuumCommand);
        }

        if (dx != 0f || dy != 0f) {
            moveCommand.set(dx * delta, dy * delta);
            activeCommands.add(moveCommand);
        }


        if (Gdx.input.isButtonPressed(keyShoot)) {
            float mouseX = GameViewport.mouseX();
            float mouseY = GameViewport.mouseY();
            shootCommand.setTarget(mouseX, mouseY);
            activeCommands.add(shootCommand);
        }

        return activeCommands;
    }
}
