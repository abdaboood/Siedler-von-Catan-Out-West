package de.uniks.stp25.component;

import de.uniks.stp25.service.sound.SoundService;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;
import java.util.Objects;

@Component(view = "SoundEffectMute.fxml")
public class SoundEffectMuteComponent extends HBox {

    @FXML
    public ToggleButton muteToggleButton;

    @Inject
    SoundService soundService;

    private ImageView soundOnIcon;
    private ImageView soundOffIcon;

    @Inject
    public SoundEffectMuteComponent() {
        // Default constructor
    }

    private void updateIconAndTooltip() {
        boolean muted = muteToggleButton.isSelected();
        muteToggleButton.setText(""); // Clear text to show only the icon
        muteToggleButton.setGraphic(muted ? soundOffIcon : soundOnIcon);
        muteToggleButton.getTooltip().setText(muted ? "Sound effects are inactive" : "Sound effects are active");
    }


    @FXML
    public void muteSoundEffect() {
        boolean mute = muteToggleButton.isSelected();
        soundService.mute(mute);

        updateIconAndTooltip();
    }

    @FXML
    public void initialize() {
        // Load icons (only once)
        soundOnIcon = new ImageView(new Image(Objects.requireNonNull(getClass().getResource("/de/uniks/stp25/icons/SoundeffectOn.png")).toExternalForm()));
        soundOffIcon = new ImageView(new Image(Objects.requireNonNull(getClass().getResource("/de/uniks/stp25/icons/SoundeffectOff.png")).toExternalForm()));
        soundOnIcon.setFitWidth(42);  // Optional: Icon-Größe anpassen
        soundOnIcon.setFitHeight(42);
        soundOffIcon.setFitWidth(42);
        soundOffIcon.setFitHeight(42);


        muteToggleButton.setStyle(

                "-fx-background-color: transparent; " +
                        "-fx-border-color: transparent; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 13px; " +
                        "-fx-padding: 5px; " +
                        "-fx-border-width: 1px;" +
                        "-fx-font-family: Ravie"

        );

        // Set initial state of the toggle button
        muteToggleButton.setSelected(soundService.isMuted());
        muteToggleButton.setCursor(Cursor.HAND);

        // Tooltip setup
        Tooltip muteTooltip = new Tooltip();
        muteToggleButton.setTooltip(muteTooltip);

        // Icon & Tooltip
        updateIconAndTooltip();

        // Tooltip and Icon update on toggle change
        muteToggleButton.selectedProperty().addListener((obs, oldVal, newVal) -> updateIconAndTooltip());
    }
}
