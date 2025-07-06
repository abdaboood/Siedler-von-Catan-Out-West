package de.uniks.stp25.service.sound;

import de.uniks.stp25.service.sound.enums.SoundEffect;
import javafx.scene.media.AudioClip;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

@Singleton
public class SoundService {
    private final Map<SoundEffect, AudioClip> clips = new EnumMap<>(SoundEffect.class);

    @Inject
    public SoundService() {
        preloadAll();
    }

    private void preloadAll() {
        for (SoundEffect effect : SoundEffect.values()) {
            URL res = getClass().getResource("/sounds/" + effect.getFilename());
            if (res == null) {
                System.err.println("Sound not found: " + effect.getFilename());
                continue;
            }
            AudioClip clip = new AudioClip(res.toExternalForm());
            clip.setVolume(0.3);
            clips.put(effect, clip);
        }
    }

    public void play(SoundEffect effect) {

        try {
            AudioClip clip = clips.get(effect);
            if (clip != null) {
                clip.play();

            }
        } catch (Exception e) {
            System.err.println("Error playing sound effect: " + effect.getFilename());
            e.printStackTrace();
            AudioClip clip = clips.get(null);
        }
    }
}
