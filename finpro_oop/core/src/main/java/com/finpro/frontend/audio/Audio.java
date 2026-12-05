package com.finpro.frontend.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Audio implements Disposable {
    public static final String MUSIC_MENU = "menu";
    public static final String MUSIC_MATCH = "match";

    private static final float MUSIC_VOLUME = 0.4f;
    private static final float SFX_VOLUME = 0.8f;

    private final Map<String, Sound> sounds = new HashMap<>();
    private final Set<String> missing = new HashSet<>();
    private Music music;
    private String musicName;

    public void click() { play("click"); }
    public void kick() { play("kick"); }
    public void whistle() { play("whistle"); }
    public void goal() { play("goal"); }
    public void concede() { play("concede"); }

    private void play(String name) {
        Sound s = sound(name);
        if (s != null) s.play(SFX_VOLUME);
    }

    private Sound sound(String name) {
        if (missing.contains(name)) return null;
        Sound s = sounds.get(name);
        if (s != null) return s;
        try {
            FileHandle fh = Gdx.files.internal("sounds/" + name + ".wav");
            if (!fh.exists()) {
                missing.add(name);
                System.out.println("[AUDIO] belum ada: sounds/" + name + ".wav");
                return null;
            }
            s = Gdx.audio.newSound(fh);
            sounds.put(name, s);
            return s;
        } catch (RuntimeException e) {
            missing.add(name);
            return null;
        }
    }

    public void playMusic(String name) {
        if (name.equals(musicName)) return;
        stopMusic();
        if (missing.contains("music/" + name)) return;
        try {
            FileHandle fh = Gdx.files.internal("music/" + name + ".mp3");
            if (!fh.exists()) {
                missing.add("music/" + name);
                System.out.println("[AUDIO] belum ada: music/" + name + ".mp3");
                return;
            }
            music = Gdx.audio.newMusic(fh);
            music.setLooping(true);
            music.setVolume(MUSIC_VOLUME);
            music.play();
            musicName = name;
        } catch (RuntimeException e) {
            missing.add("music/" + name);
        }
    }

    private void stopMusic() {
        if (music != null) {
            music.dispose();
            music = null;
        }
        musicName = null;
    }

    @Override
    public void dispose() {
        stopMusic();
        for (Sound s : sounds.values()) s.dispose();
        sounds.clear();
    }
}