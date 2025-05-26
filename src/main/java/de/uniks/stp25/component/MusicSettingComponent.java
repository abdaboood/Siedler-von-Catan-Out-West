package de.uniks.stp25.component;

import de.uniks.stp25.service.MusicService;
import de.uniks.stp25.util.Constants;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import javafx.scene.image.ImageView;


import javax.inject.Inject;
import java.util.Objects;

@Component(view = "MusicSettingComponent.fxml")
public class MusicSettingComponent extends HBox {

    @FXML
    public Button musicButton;
    @FXML
    public HBox musicContainer;
    @FXML
    private Slider volumeSlider;
    @FXML
    private ImageView stopMusicImage;
    @FXML
    private ImageView muteImage;
    @FXML
    private Image mutedIcon;// = new Image(Constants.MUTE_ICON_PATH);
    @FXML
    private Image unmutedIcon;// = new Image(Constants.UNMUTE_ICON_PATH);

    public MusicService musicService;

    @Inject
    public MusicSettingComponent(MusicService musicService) {
        this.musicService = musicService;
    }

    @OnRender
    public void render() {
        if (musicService != null) {
            musicService.playMusic();
        } else {
            System.out.println("No music service available");
        }

        //set initial volume
        volumeSlider.setMin(0);
        volumeSlider.setMax(1);
        volumeSlider.setValue(musicService.getVolume());

        //set changing volume
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            musicService.setVolume(newVal.doubleValue());
        });
//        mutedIcon = new Image(Objects.requireNonNull(getClass().getResource("/de/uniks/stp25/music/mute.png")).toString());
//        //unmutedIcon = new Image(Constants.UNMUTE_ICON_PATH);
//
//        //show muteIcon
//        muteImage.setImage(unmutedIcon);

        musicContainer.setDisable(true);
        musicContainer.setVisible(false);
    }

    public void lastTrack() {
        musicService.lastTrack();
    }

    public void mute() {
        musicService.mute();
    }

    public void nextTrack() {
        musicService.nextTrack();
    }

    public void playPause() {
        musicService.pauseMusic();
    }

    public void headToMusicSettings(){
        if (musicButton.getEffect() == null) {
            musicButton.setEffect(new BoxBlur());
            musicContainer.setDisable(false);
            musicContainer.setVisible(true);
        } else {
            musicButton.setEffect(null);
            musicContainer.setDisable(true);
            musicContainer.setVisible(false);
        }
    }

}
