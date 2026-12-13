package com.kelompok12.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.kelompok12.frontend.MainMenu.MainMenuScreen;
import com.kelompok12.frontend.core.GameViewport;
import com.kelompok12.frontend.leaderboard.ScoreEntry;
import com.kelompok12.frontend.leaderboard.ScoreboardFacade;
import com.kelompok12.frontend.systems.AudioManager;
import com.kelompok12.frontend.systems.StageFacade;

import java.util.ArrayList;
import java.util.List;

public class Main extends ApplicationAdapter {
    private static final String PLAYER_NAME = "Orang ganteng";
    private static final float MAX_SCORE_TIME_SECONDS = 300f;

    private StageFacade stage;
    private MainMenuScreen mainMenuScreen;
    private boolean inMenu = true;
    private ScoreboardFacade scoreboard;

    @Override
    public void create() {
        scoreboard = new ScoreboardFacade("https://finpro12.up.railway.app");
        mainMenuScreen = new MainMenuScreen(
            this,
            this::startOrResumeGame,
            this::openLeaderboard
        );
        mainMenuScreen.show();
        GameViewport.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private void startOrResumeGame() {
        if (stage != null) {
            stage.dispose();
        }
        stage = createStage();
        inMenu = false;
        Gdx.input.setInputProcessor(null);
        GameViewport.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private StageFacade createStage() {
        return new StageFacade(
            this::openMainMenuFromPause,
            this::restartGame,
            this::finishGameAndSubmitScore,
            this::exitToMenuAndReset
        );
    }

    private void restartGame() {
        if (stage != null) {
            stage.dispose();
            stage = null;
        }
        startOrResumeGame();
    }

    private void exitToMenuAndReset() {
        if (stage != null) {
            stage.dispose();
            stage = null;
        }
        inMenu = true;
        mainMenuScreen.show();
        GameViewport.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private void openLeaderboard() {
        mainMenuScreen.showLeaderboardLoading();
        scoreboard.fetchTop5Entries(
            entries -> {
                List<String> lines = new ArrayList<>();
                int rank = 1;
                for (ScoreEntry e : entries) {
                    lines.add(rank + ". " + e.getPlayerName() + " - " + e.getScore() + " pts (Wave " + e.getWaveReached() + ")");
                    rank++;
                }
                mainMenuScreen.setLeaderboardEntries(lines);
            },
            err -> mainMenuScreen.setLeaderboardEntries(List.of(err))
        );
    }

    private void openMainMenuFromPause() {
        inMenu = true;
        mainMenuScreen.show();
        GameViewport.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void resize(int width, int height) {
        GameViewport.resize(width, height);
        if (mainMenuScreen != null) {
            mainMenuScreen.resize(width, height);
        }
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        if (inMenu) {
            mainMenuScreen.render(delta);
        } else if (stage != null) {
            stage.update(delta);
            if (inMenu) {
                mainMenuScreen.render(delta);
            } else if (stage != null) {
                stage.render(delta);
            } else {
                mainMenuScreen.render(delta);
            }
        }
    }

    private void finishGameAndSubmitScore() {
        StageFacade completedStage = stage;
        if (completedStage == null) {
            return;
        }

        float timeRemaining = Math.max(
            0f,
            Math.min(MAX_SCORE_TIME_SECONDS, completedStage.getTimeRemaining())
        );
        ScoreEntry finalScore = new ScoreEntry(
            PLAYER_NAME,
            completedStage.getScore(),
            completedStage.getCurrentWave(),
            timeRemaining
        );

        completedStage.dispose();
        stage = null;
        inMenu = true;
        mainMenuScreen.show();
        mainMenuScreen.showLeaderboardLoading();

        scoreboard.submitScore(finalScore, success -> {
            if (success) {
                openLeaderboard();
            } else {
                mainMenuScreen.setLeaderboardEntries(
                    List.of("Skor gagal disimpan ke backend.")
                );
            }
        });
    }

    @Override
    public void dispose() {
        if (stage != null) {
            stage.dispose();
        }
        if (mainMenuScreen != null) {
            mainMenuScreen.dispose();
        }
        AudioManager.getInstance().dispose();
    }
}
