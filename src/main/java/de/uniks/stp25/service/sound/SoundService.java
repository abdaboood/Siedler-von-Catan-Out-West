package de.uniks.stp25.service.sound;

import de.uniks.stp25.service.sound.enums.SoundEffect;
import de.uniks.stp25.util.Constants;
import javafx.scene.media.AudioClip;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

@Singleton
public class SoundService {
    private final Map<SoundEffect, AudioClip> clips = new EnumMap<>(SoundEffect.class);
    private boolean soundEffectsEnabled = true;

    @Inject
    public SoundService() {
        preloadAll();
    }

    private void preloadAll() {
        if (Constants.isRunningInCI()) {
            return;
        }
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
        if (!soundEffectsEnabled) return;
        if (!Constants.isRunningInCI()) {
            AudioClip clip = clips.get(effect);
            if (clip != null) {
                clip.play();
            }
        } else {
            return;
        }
    }

    public void setSoundEffectsEnabled(boolean enabled) {
        this.soundEffectsEnabled = enabled;
    }

    public boolean isSoundEffectsEnabled() {
        return soundEffectsEnabled;
    }
}