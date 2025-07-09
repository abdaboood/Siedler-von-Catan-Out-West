package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

import static de.uniks.stp25.service.sound.enums.SoundEffect.LEAVE;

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
    @Inject
    Subscriber subscriber;
    @Inject
    PioneersApi pioneersApi;

    @Inject
    TokenStorage tokenStorage;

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
        if (soundService != null) {
            try {
                soundService.play(LEAVE);
            } catch (Exception e) {
                System.err.println("Fehler beim Abspielen des Sounds: " + e);
            }
        }
        subscriber.subscribe(pioneersApi.patchPlayerActivity(false, tokenStorage.getGameId(), tokenStorage.getUserId()),
                response -> {
                    if (response.isSuccessful()) {
                        Platform.runLater(() -> app.show("/mainScreen"));
                    } else {
                        System.err.println("Failed to update player activity: " + response.message());
                    }
                },
                throwable -> System.err.println("Error updating player activity: " + throwable.getMessage())
        );

    }

    @FXML
    public void onNoButtonClicked() {
        if (onClose != null) onClose.run();
    }

    @OnDestroy
    public void onDestroy() {
        if (subscriber != null) {
            subscriber.dispose();
        }
    }
}
