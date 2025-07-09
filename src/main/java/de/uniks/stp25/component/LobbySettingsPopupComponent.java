package de.uniks.stp25.component;
//TODO Destroy Methode einarbeiten oder erklaeren wieso nicht noetig

import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.GameSettingsDto;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Component(view = "LobbySettingsPopup.fxml")
public class LobbySettingsPopupComponent extends StackPane {
    @FXML
    ComboBox<Integer> victoryPointsMenu;
    @FXML
    ComboBox<Integer> mapSizeMenu;
    @FXML
    TextField nameField;
    @FXML
    TextField passwordField;

    private GameDto gameDto;
    @Inject
    GamesApi gamesApi;
    public VBox mainBox;

    int mapRadius;
    int victoryPoints;
    public GameSettingsDto gameSettings;


    @Inject
    public LobbySettingsPopupComponent() {
    }

    @OnRender
    public void render() {
        mapSizeMenu.getItems().addAll(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        mapSizeMenu.setValue(2); // Default value
        // Set values for victory points
        victoryPointsMenu.getItems().addAll(3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15);
        victoryPointsMenu.setValue(10); // Default value
    }

    @FXML
    public void handleVictoryPointsSelection() {
        Integer selectedValue = victoryPointsMenu.getValue();
        if (selectedValue != null) {
            // Update game settings with the selected victory points
            this.victoryPoints = selectedValue;
            this.gameSettings = new GameSettingsDto(mapRadius, victoryPoints);
        }
        this.gameDto = new GameDto(
                gameDto.createdAt(),
                gameDto.updatedAt(),
                gameDto._id(),
                gameDto.name(),
                gameDto.owner(),
                gameDto.members(),
                gameDto.started(),
                gameSettings
        );
    }

    @FXML
    public void handleMapSizeSelection() {
        Integer selectedValue = mapSizeMenu.getValue();
        if (selectedValue != null) {
            this.mapRadius = selectedValue;
            this.gameSettings = new GameSettingsDto(mapRadius, victoryPoints);
        }
        this.gameDto = new GameDto(
                gameDto.createdAt(),
                gameDto.updatedAt(),
                gameDto._id(),
                gameDto.name(),
                gameDto.owner(),
                gameDto.members(),
                gameDto.started(),
                gameSettings
        );
    }

    public void setGameDto(GameDto gameDto) {
        this.gameDto = gameDto;
        // Set the initial values in the fields based on the gameDto
        if (gameSettings == null) {
            mapRadius = gameDto.settings().mapRadius();
            victoryPoints = gameDto.settings().victoryPoints();
            gameSettings = gameDto.settings();
        }

        nameField.clear();
        passwordField.clear();
    }

    @FXML
    public void onApply() {
        String newName = nameField.getText().isBlank() ? null : nameField.getText();
        String newPassword = passwordField.getText().isBlank() ? null : passwordField.getText();

        // if both fields are empty, do not update
        if (newName == null && newPassword == null && gameSettings.victoryPoints() == gameDto.settings().victoryPoints() && gameSettings.mapRadius() == gameDto.settings().mapRadius()) {
            closePopup();
            return;
        }
        gamesApi.patchGame(gameDto._id(), gameDto.owner(), newName, newPassword, gameDto.started(), gameSettings)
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

    public GameDto getGameDto() {
        return this.gameDto;
    }


}
