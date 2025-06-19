package de.uniks.stp25.component;
//TODO Destroy Methode einarbeiten oder erklaeren wieso nicht noetig
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.dto.GameDto;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;

@Component(view = "LobbySettingsPopup.fxml")
public class LobbySettingsPopupComponent extends StackPane {
    @FXML
    TextField nameField;
    @FXML
    TextField passwordField;

    private GameDto gameDto;
    @Inject
    GamesApi gamesApi;
    public VBox mainBox;


    @Inject
    public LobbySettingsPopupComponent() {
    }

    public void setGameDto(GameDto gameDto) {
        this.gameDto = gameDto;

        nameField.clear();
        passwordField.clear();
    }

    @FXML
    public void onApply() {
        String newName = nameField.getText().isBlank() ? null : nameField.getText();
        String newPassword = passwordField.getText().isBlank() ? null : passwordField.getText();

        // if both fields are empty, do not update
        if (newName == null && newPassword == null) {
            closePopup();
            return;
        }
        gamesApi.patchGame(gameDto._id(), gameDto.owner(), newName, newPassword)
                .subscribe(response -> Platform.runLater(() -> {
                    if (response.isSuccessful()) {
                        gameDto = response.body();
                        closePopup();
                    } else {
                        System.out.println("Error updating game settings: " + response.message());
                    }
                }));
    }

    @FXML
    public void onDiscard() {
        closePopup();
    }
    private void closePopup() {
        if (mainBox != null) {
            mainBox.setDisable(false);
            mainBox.setEffect(null);
        }
        ((Pane) getParent()).getChildren().remove(this);
    }
}
