package de.uniks.stp25.service;

import de.uniks.stp25.util.Constants;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import javax.inject.Inject;
import java.util.List;

public class MusicService {
    private MediaPlayer mediaPlayer;
    private final List<String> trackFiles = List.of(Constants.TRACK_1, Constants.TRACK_2, Constants.TRACK_3, Constants.TRACK_4);
    private final String currentTrack = trackFiles.get(1);
    private int currentIndex = 1;
    private double currentVolume = 0.2;

    @Inject
    public MusicService() {
        playMusic();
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
        if (mediaPlayer == null) {
            //start music
            Media media = new Media(currentTrack);
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setVolume(currentVolume);
            mediaPlayer.setOnReady(this::playCurrentTrack);
        } else {
            //resume music
            mediaPlayer.play();
        }
    }

    public void nextTrack() {
        //get next Track from list
        currentIndex = (currentIndex + 1) % trackFiles.size();
        playCurrentTrack();
    }

    public void lastTrack() {
        //get previous Track from list
        currentIndex = (currentIndex - 1 + trackFiles.size()) % trackFiles.size();
        playCurrentTrack();
    }

    private void playCurrentTrack() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }

        Media media = new Media(trackFiles.get(currentIndex));
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setVolume(currentVolume);

        mediaPlayer.setOnEndOfMedia(() -> {
            currentIndex = (currentIndex + 1) % trackFiles.size();
            playCurrentTrack();
        });

        mediaPlayer.play();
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

    public boolean isPaused(){
        return mediaPlayer.getStatus() == MediaPlayer.Status.PAUSED;
    }
}
