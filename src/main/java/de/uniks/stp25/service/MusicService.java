package de.uniks.stp25.service;

import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.MediaProvider;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import javax.inject.Inject;
import java.util.List;

public class MusicService {
    private final MediaProvider mediaProvider;

    private MediaPlayer mediaPlayer;
    private final List<String> trackFiles = List.of(Constants.TRACK_1, Constants.TRACK_2, Constants.TRACK_3, Constants.TRACK_4);
    private final String currentTrack = trackFiles.get(1);
    private int currentIndex = 1;
    private double currentVolume = 0.2;

    @Inject
    public MusicService(MediaProvider mediaProvider) {
        this.mediaProvider = mediaProvider;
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
            Media media = mediaProvider.provide(currentTrack);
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

    public void playCurrentTrack() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }

        Media media = mediaProvider.provide(trackFiles.get(currentIndex));
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setVolume(currentVolume);

        mediaPlayer.setOnEndOfMedia(this::nextTrack);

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
