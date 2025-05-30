package de.uniks.stp25.component;

import de.uniks.stp25.service.MusicService;
import de.uniks.stp25.util.Constants;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import javafx.scene.image.ImageView;


import javax.inject.Inject;

@Component(view = "MusicSettingComponent.fxml")
public class MusicSettingComponent extends HBox {

    @FXML
    public Button musicButton;
    @FXML
    public HBox musicPopUp;
    @FXML
    private Slider volumeSlider;
    @FXML
    private ImageView stopMusicImage;
    @FXML
    private ImageView muteImage;

    public MusicService musicService;

    @Inject
    public MusicSettingComponent(MusicService musicService) {
        this.musicService = musicService;
    }

    @OnRender
    public void render() {
        if (musicService != null && !musicService.isPaused()) {
            musicService.playMusic();
        }

        if (musicService != null && !musicService.isMuted()) {
            muteImage.setImage(Constants.UNMUTE_ICON);
        } else {
            muteImage.setImage(Constants.MUTE_ICON);
        }

        if (musicService.isPaused()) {
            stopMusicImage.setImage(Constants.PLAY_ICON);
        } else {
            stopMusicImage.setImage(Constants.PAUSE_ICON);
        }


        //set initial volume
        volumeSlider.setMin(0);
        volumeSlider.setMax(1);
        volumeSlider.setValue(musicService.getVolume());

        //set changing volume
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            musicService.setVolume(newVal.doubleValue());
            if (musicService.getVolume() == 0.0) {
                muteImage.setImage(Constants.MUTE_ICON);
            } else if (musicService.getVolume() != 0.0 && !musicService.isMuted()){
                muteImage.setImage(Constants.UNMUTE_ICON);
            }
        });

        musicPopUp.setDisable(true);
        musicPopUp.setVisible(false);
    }

    public void lastTrack() {
        musicService.lastTrack();
    }

    public void mute() {
        musicService.mute();
        if (musicService.isMuted()) {
            muteImage.setImage(Constants.MUTE_ICON);
        } else {
            muteImage.setImage(Constants.UNMUTE_ICON);
        }
    }

    public void nextTrack() {
        musicService.nextTrack();
    }

    public void playPause() {
        boolean wasPlaying = !musicService.isPaused();
        musicService.pauseMusic();
        if (wasPlaying) {
            stopMusicImage.setImage(Constants.PLAY_ICON);
        } else {
            stopMusicImage.setImage(Constants.PAUSE_ICON);
        }
        musicService.pauseMusic();
    }

    public void headToMusicSettings() {
        if (musicButton.getEffect() == null) {
            musicButton.setEffect(new BoxBlur());
            musicPopUp.setDisable(false);
            musicPopUp.setVisible(true);
        } else {
            musicButton.setEffect(null);
            musicPopUp.setDisable(true);
            musicPopUp.setVisible(false);
        }
    }

}
