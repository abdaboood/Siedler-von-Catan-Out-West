package de.uniks.stp25.component;


import de.uniks.stp25.service.sound.SoundService;
import javafx.fxml.FXML;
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

        muteToggleButton.setText(mute ? "🔇" : "🔊");
    }

    @FXML
    public void initialize() {
        // Set initial state of the toggle button
        muteToggleButton.setSelected(soundService.isMuted());
        muteToggleButton.setText(soundService.isMuted() ? "🔇" : "🔊");
        muteToggleButton.setStyle(
                "-fx-background-color: transparent; " +
                        "-fx-text-fill: black; " +
                        "-fx-font-size: 12px; " +
                        "-fx-padding: 5px; " +
                        "-fx-border-color: white; " +
                        "-fx-border-width: 1px;" +
                        "-fx-font-family: Ravie"
        );

        // Tooltip setup
        Tooltip muteTooltip = new Tooltip(soundService.isMuted() ? "Sound effects are inactive" : "Sound effects are active");
        muteToggleButton.setTooltip(muteTooltip);

        // Tooltip update on toggle change
        muteToggleButton.selectedProperty().addListener((obs, oldVal, newVal) -> {
            muteTooltip.setText(newVal ? "Sound effects are inactive" : "Sound effects are active");
        });
    }

}
