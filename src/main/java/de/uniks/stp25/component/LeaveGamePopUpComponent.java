package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.service.sound.enums.SoundEffect;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;

@Component(view = "LeaveGamePopUp.fxml")
public class LeaveGamePopUpComponent extends StackPane {

    @FXML
    StackPane root;
    @FXML
    Button yesButton, noButton;
    @FXML
    ImageView signImage;

    @Inject
    public App app;
    @Inject
    SoundService soundService;

    Runnable onClose;

    @Inject
    public LeaveGamePopUpComponent() {
    }
    
    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    @FXML
    public void onYesButtonClicked() {
        if (onClose != null) onClose.run();
        soundService.play(SoundEffect.LEAVE);
        app.show("/mainScreen");
    }

    @FXML
    public void onNoButtonClicked() {
        if (onClose != null) onClose.run();
    }
}
