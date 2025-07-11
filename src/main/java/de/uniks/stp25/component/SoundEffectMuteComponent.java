package de.uniks.stp25.component;


import de.uniks.stp25.service.sound.SoundService;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;

@Component(view = "SoundEffectMute.fxml")
public class SoundEffectMuteComponent extends HBox {

    @FXML
    public ToggleButton muteToggleButton;

    @Inject
    SoundService soundService;

    @Inject
    public SoundEffectMuteComponent() {
        // Default constructor
    }

    @FXML
    public void muteSoundEffect() {
        boolean mute = muteToggleButton.isSelected();
        soundService.mute(mute);

        muteToggleButton.setText(mute ? "no soundseffects 🔇" : "soundeffects 🔊");
    }

    @FXML
    public void initialize() {
        // Set initial state of the toggle button
        muteToggleButton.setSelected(soundService.isMuted());
        muteToggleButton.setText(soundService.isMuted() ? "no soundseffects 🔇" : "soundeffects 🔊");
        muteToggleButton.setStyle(

                "-fx-background-color: transparent; " +
                        "-fx-border-color: transparent; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 13px; " +
                        "-fx-padding: 5px; " +
                        "-fx-border-width: 1px;" +
                        "-fx-font-family: Ravie"

        );
        muteToggleButton.setOnMouseEntered(event -> muteToggleButton.setCursor(Cursor.HAND));
        muteToggleButton.setOnMouseExited(event -> muteToggleButton.setCursor(Cursor.DEFAULT));

        // Tooltip setup
        Tooltip muteTooltip = new Tooltip(soundService.isMuted() ? "Sound effects are inactive" : "Sound effects are active");
        muteToggleButton.setTooltip(muteTooltip);

        // Tooltip update on toggle change
        muteToggleButton.selectedProperty().addListener((obs, oldVal, newVal) -> muteTooltip.setText(newVal ? "Sound effects are inactive" : "Sound effects are active"));
    }

}
