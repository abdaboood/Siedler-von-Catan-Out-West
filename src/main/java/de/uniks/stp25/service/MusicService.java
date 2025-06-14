package de.uniks.stp25.service;

import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.MediaProvider;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import javax.inject.Inject;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MusicService {
    private static final Logger LOGGER = Logger.getLogger(MusicService.class.getName());

    private final MediaProvider mediaProvider;
    private final List<String> trackFiles;
    private MediaPlayer mediaPlayer;
    private int currentIndex = 1;
    private double currentVolume = 0.2;

    @Inject
    public MusicService(MediaProvider mediaProvider) {
        this.mediaProvider = mediaProvider;
        this.trackFiles = List.of(Constants.TRACK_1, Constants.TRACK_2, Constants.TRACK_3, Constants.TRACK_4);

        if (!Constants.isRunningInCI()) {
            playMusic();
        }
    }

    public void pauseMusic() {
        if (mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
        }
        if (mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.PAUSED) {
            playMusic();
        }
    }

    public void playMusic() {
        if (!Constants.isRunningInCI()) {
            return;
        }

        if (mediaPlayer == null) {
            playCurrentTrack();
        } else {
            mediaPlayer.play();
        }
    }

    public void nextTrack() {
        if (!Constants.isRunningInCI()) return;
        currentIndex = (currentIndex + 1) % trackFiles.size();
        playCurrentTrack();
    }

    public void lastTrack() {
        if (!Constants.isRunningInCI()) return;
        currentIndex = (currentIndex - 1 + trackFiles.size()) % trackFiles.size();
        playCurrentTrack();
    }

    private void playCurrentTrack() {
        if (!Constants.isRunningInCI()) return;

        String track = trackFiles.get(currentIndex);
        Media media = mediaProvider.provide(track);

        if (media == null) {
            LOGGER.log(Level.WARNING, "Media is null for track: " + track);
            return;
        }

        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        try {
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setVolume(currentVolume);
            mediaPlayer.setOnEndOfMedia(this::nextTrack);
            mediaPlayer.play();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating media player: " + e.getMessage());
        }
    }

    public void mute() {
        mediaPlayer.setMute(!mediaPlayer.isMute());
    }

    public double getVolume() {
        if (mediaPlayer != null) {
            return mediaPlayer.getVolume();
        }
        return 0.3;
    }

    public void setVolume(double volume) {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volume);
            currentVolume = volume;
        }
    }

    public boolean isMuted() {
        return mediaPlayer.isMute();
    }

    public boolean isPaused() {
        return mediaPlayer.getStatus() == MediaPlayer.Status.PAUSED;
    }
}
