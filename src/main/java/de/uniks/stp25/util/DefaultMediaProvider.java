package de.uniks.stp25.util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import javax.inject.Inject;

public class DefaultMediaProvider implements MediaProvider {
    @Inject
    public DefaultMediaProvider() {}

    @Override
    public MediaPlayer getWelcomeMediaPlayer() {
        Media media = new Media(getClass().getResource("/videos/background.mp4").toExternalForm());
        return new MediaPlayer(media);
    }
}
