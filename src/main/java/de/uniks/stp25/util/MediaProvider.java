package de.uniks.stp25.util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public interface MediaProvider {
    MediaPlayer getWelcomeMediaPlayer();
    Media provide(String resourcePath);
}
