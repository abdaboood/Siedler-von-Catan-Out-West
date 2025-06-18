package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;

@Component(view = "LeaveGamePopUp.fxml")
public class LeaveGamePopUpComponent extends StackPane {

    @FXML
    Button yesButton, noButton;
    @FXML
    ImageView signImage;

    @Inject
    public GamesApi gamesApi;
    @Inject
    GameMembersApi gameMembersApi;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public App app;

    GameDto gameDto;
    Runnable onClose; // Callback zum Entfernen des Popups (vom Controller gesetzt)

    @Inject
    public LeaveGamePopUpComponent() {
    }

    @FXML
    public void initialize() {
        // Bild aus Ressourcen laden
        signImage.setImage(new Image(
                getClass().getResource("/de/uniks/stp25/icons/leaveSignpost.png").toExternalForm()
        ));
    }

    public void setGameDto(GameDto gameDto) {
        this.gameDto = gameDto;
    }

    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    @FXML
    public void onYesButtonClicked() {
        if (gameDto == null) return;
        yesButton.setDisable(true);
        if (isOwner()) {
            // Spiel löschen
            gamesApi.deleteGame(gameDto._id()).subscribe(response -> {
                Platform.runLater(() -> {
                    if (response.isSuccessful()) {
                        closeAndGoToMain();
                    } else {
                        showError("Fehler beim Löschen des Spiels!");
                    }
                });
            }, throwable -> Platform.runLater(() -> showError("Fehler beim Löschen: " + throwable.getMessage())));
        } else {
            // Spiel verlassen (Member)
            gameMembersApi.deleteMember(gameDto._id(), tokenStorage.getUserId()).subscribe(response -> {
                Platform.runLater(() -> {
                    if (response.isSuccessful()) {
                        closeAndGoToMain();
                    } else {
                        showError("Fehler beim Verlassen des Spiels!");
                    }
                });
            }, throwable -> Platform.runLater(() -> showError("Fehler beim Verlassen: " + throwable.getMessage())));
        }
    }

    @FXML
    public void onNoButtonClicked() {
        if (onClose != null) onClose.run();
    }

    private boolean isOwner() {
        return gameDto != null && gameDto.owner().equals(tokenStorage.getUserId());
    }

    private void closeAndGoToMain() {
        if (onClose != null) onClose.run();
        app.show("/mainScreen");
    }

    private void showError(String message) {
        //    leaveMessageLabel.setText(message);
        yesButton.setDisable(false);
    }

}
