package de.uniks.stp25.util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public interface MediaProvider {
    Media provide(String source);

    MediaPlayer getWelcomeMediaPlayer();

    MediaPlayer getMediaPlayer(String source);

    Boolean isTest();

    default Media safeProvide(String source) {
        try {
            return provide(source);
        } catch (Exception e) {
            return null;
        }
    }
}