package de.uniks.stp25.component;

import de.uniks.stp25.service.MusicService;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.util.Constants;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Component(view = "MusicSettingComponent.fxml")
public class MusicSettingComponent extends HBox {

    @FXML
    public Button musicButton;
    @FXML
    public HBox musicPopUp;
    @FXML
    public Slider volumeSlider;
    @FXML
    public ImageView stopMusicImage;
    @FXML
    public ImageView muteImage;
    @FXML
    ToggleButton soundEffectsToggleButton;

    public MusicService musicService;

    private ChangeListener<Number> volumeListener;


    public SoundService soundService;

    @Inject
    public MusicSettingComponent(MusicService musicService, SoundService soundService) {
        this.musicService = musicService;
        this.soundService = soundService;
    }

    @FXML
    public void initialize() {
        soundEffectsToggleButton.setSelected(!soundService.isSoundEffectsEnabled());

    }

    @OnRender
    public void render() {
        if (musicService != null && !musicService.isPaused()) {
            musicService.playMusic();


        }

        assert musicService != null;
        muteImage.setImage(musicService.isMuted() ? Constants.MUTE_ICON : Constants.UNMUTE_ICON);
        stopMusicImage.setImage(musicService.isPaused() ? Constants.PLAY_ICON : Constants.PAUSE_ICON);

        volumeSlider.setMin(0);
        volumeSlider.setMax(1);
        volumeSlider.setValue(musicService.getVolume());

        if (volumeListener == null) {
            volumeListener = (obs, oldVal, newVal) -> {
                musicService.setVolume(newVal.doubleValue());
                muteImage.setImage(musicService.getVolume() == 0.0
                        ? Constants.MUTE_ICON
                        : Constants.UNMUTE_ICON);
            };
            volumeSlider.valueProperty().addListener(volumeListener);
        }

        musicPopUp.setDisable(true);
        musicPopUp.setVisible(false);

        updateSoundEffectsToggleIcon();
    }

    public void muteSoundeffects() {
        // Toggle-Button-Zustand übernehmen (selected = aus)
        boolean soundOn = !soundEffectsToggleButton.isSelected();
        soundService.setSoundEffectsEnabled(soundOn);
        // Icon im ToggleButton anpassen
        updateSoundEffectsToggleIcon();
    }

    private void updateSoundEffectsToggleIcon() {
        boolean soundOn = soundService.isSoundEffectsEnabled();
        soundEffectsToggleButton.setGraphic(
                new ImageView(soundOn ? Constants.UNMUTE_ICON : Constants.MUTE_ICON)
        );
    }

    @OnDestroy
    public void destroy() {
        if (volumeListener != null) {
            volumeSlider.valueProperty().removeListener(volumeListener);
            volumeListener = null;
        }
        this.getChildren().clear();
    }

    public void lastTrack() {
        musicService.lastTrack();
    }

    public void mute() {
        musicService.mute();
        muteImage.setImage(musicService.isMuted() ? Constants.MUTE_ICON : Constants.UNMUTE_ICON);
    }

    public void nextTrack() {
        musicService.nextTrack();
    }

    public void playPause() {
        boolean wasPlaying = !musicService.isPaused();
        musicService.pauseMusic();
        stopMusicImage.setImage(wasPlaying ? Constants.PLAY_ICON : Constants.PAUSE_ICON);
    }

    public void headToMusicSettings() {
        boolean isOpen = musicButton.getEffect() != null;
        musicButton.setEffect(isOpen ? null : new BoxBlur());
        musicPopUp.setDisable(isOpen);
        musicPopUp.setVisible(!isOpen);
    }
}
