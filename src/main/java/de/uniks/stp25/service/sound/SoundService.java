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
            // 1. Resource im JAR/Classpath finden
            URL res = getClass().getResource("/sounds/" + effect.getFilename());
            if (res == null) {
                System.err.println("Sound not found: " + effect.getFilename());
                continue;
            }
            // 2. In eine URI-String umwandeln
            String source = res.toExternalForm();
            // 3. Dem Provider übergeben
            MediaPlayer mp = mediaProvider.getMediaPlayer(source);
            if (mp != null) {
                mp.setVolume(0.3);  // z.B. 30 %
                clips.put(effect, mp);
            }
        }
    }


    public void play(SoundEffect effect) {
        MediaPlayer mp = clips.get(effect);
        if (mp != null && !mediaProvider.isTest()) {
            mp.stop();   // Reset auf Anfang
            mp.play();
        }
    }
}
