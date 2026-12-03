package com.kelompok12.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;

import java.util.HashMap;
import java.util.Map;

public class AudioManager {
    private static AudioManager instance;

    private final Map<String, Sound> sfxMap = new HashMap<>();
    private final Map<String, Music> bgmMap = new HashMap<>();
    private Music currentBgm;
    private String currentBgmKey;

    private float bgmVolume = 0.5f;
    private float sfxVolume = 0.8f;
    private boolean muted = false;

    private AudioManager() {}

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    public void loadSfx(String key, String filePath) {
        if (Gdx.files == null || Gdx.audio == null || sfxMap.containsKey(key)) return;
        FileHandle file = Gdx.files.internal(filePath);
        if (file.exists()) {
            sfxMap.put(key, Gdx.audio.newSound(file));
        }
    }

    public void loadBgm(String key, String filePath) {
        if (Gdx.files == null || Gdx.audio == null || bgmMap.containsKey(key)) return;
        FileHandle file = Gdx.files.internal(filePath);
        if (file.exists()) {
            Music music = Gdx.audio.newMusic(file);
            music.setLooping(true);
            bgmMap.put(key, music);
        }
    }

    public void playSfx(String key) {
        if (muted) return;
        Sound sound = sfxMap.get(key);
        if (sound != null) {
            sound.play(sfxVolume);
        }
    }

    public void playBgm(String key) {
        if (key.equals(currentBgmKey) && currentBgm != null && currentBgm.isPlaying()) return;
        stopBgm();
        Music next = bgmMap.get(key);
        if (next != null) {
            currentBgm = next;
            currentBgmKey = key;
            currentBgm.setVolume(muted ? 0f : bgmVolume);
            currentBgm.play();
        }
    }

    public void stopBgm() {
        if (currentBgm != null) {
            currentBgm.stop();
        }
        currentBgmKey = null;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (currentBgm != null) {
            currentBgm.setVolume(muted ? 0f : bgmVolume);
        }
    }

    public boolean isMuted() {
        return muted;
    }

    public void setBgmVolume(float volume) {
        this.bgmVolume = Math.max(0f, Math.min(1f, volume));
        if (currentBgm != null && !muted) {
            currentBgm.setVolume(this.bgmVolume);
        }
    }

    public void setSfxVolume(float volume) {
        this.sfxVolume = Math.max(0f, Math.min(1f, volume));
    }

    public void dispose() {
        for (Sound s : sfxMap.values()) s.dispose();
        for (Music m : bgmMap.values()) m.dispose();
        sfxMap.clear();
        bgmMap.clear();
        currentBgm = null;
        currentBgmKey = null;
    }
}
