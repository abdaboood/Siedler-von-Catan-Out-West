package de.uniks.stp25.service.sound;

import de.uniks.stp25.service.sound.enums.SoundEffect;
import de.uniks.stp25.util.MediaProvider;
import javafx.scene.media.MediaPlayer;
import javax.inject.Inject;
import javax.inject.Singleton;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

@Singleton
public class SoundService {
    private final Map<SoundEffect, MediaPlayer> clips = new EnumMap<>(SoundEffect.class);
    private final MediaProvider mediaProvider;

    @Inject
    public SoundService(MediaProvider mediaProvider) {
        this.mediaProvider = mediaProvider;
        preloadAll();
    }

    private void preloadAll() {
        for (SoundEffect effect : SoundEffect.values()) {
            // Locate the resource on the classpath
            URL res = getClass().getResource("/sounds/" + effect.getFilename());
            if (res == null) {
                System.err.println("Sound not found: " + effect.getFilename());
                continue;
            }
            // Convert it to a URI string
            String source = res.toExternalForm();
            // Pass it to the MediaProvider
            MediaPlayer mp = mediaProvider.getMediaPlayer(source);
            if (mp != null) {
                mp.setVolume(0.3);  // e.g., set volume to 30%
                clips.put(effect, mp);
            }
        }
    }


    public void play(SoundEffect effect) {
        MediaPlayer mp = clips.get(effect);
        // Only play if not in test mode
        if (mp != null && !mediaProvider.isTest()) {
            mp.stop();   // Reset to start
            mp.play();
        }
    }
}
