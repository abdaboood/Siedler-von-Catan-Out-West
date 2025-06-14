package de.uniks.stp25.util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import javax.inject.Inject;

public class DefaultMediaProvider implements MediaProvider {

    @Inject
    public DefaultMediaProvider() {
    }

    @Override
    public Media provide(String source) {
        try {
            return new Media(source);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public MediaPlayer getWelcomeMediaPlayer() {
        return Constants.getBackgroundVideo();
    }

    @Override
    public MediaPlayer getMediaPlayer(String source) {
        Media media = provide(source);
        return media != null ? new MediaPlayer(media) : null;
    }


    @Override
    public Boolean isTest() {
        return false;
    }

}