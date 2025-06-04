package de.uniks.stp25.util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import javax.inject.Inject;
import java.net.URL;

public class DefaultMediaProvider implements MediaProvider {
    @Inject
    public DefaultMediaProvider() {}

    @Override
    public MediaPlayer getWelcomeMediaPlayer() {
        return Constants.BACKGROUND_VIDEO;
    }

    @Override
    public Media provide(String resourcePath) {
        return new Media(resourcePath);
    }
}
