package de.uniks.stp25.component;

import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.MapTemplatesApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.GameSettingsDto;
import de.uniks.stp25.api.dto.MapTemplateDto;
import de.uniks.stp25.ws.EventListener;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

@Component(view = "LobbySettingsPopup.fxml")
public class LobbySettingsPopupComponent extends StackPane {
    // ------ fxml objects ------ //
    @FXML
    public RadioButton mapSizeRadioButton;
    @FXML
    public ComboBox<String> mapSelectionMenu;
    @FXML
    public RadioButton mapSelectRadioButton;
    @FXML
    Button applyButton;
    @FXML
    ComboBox<Integer> victoryPointsMenu;
    @FXML
    ComboBox<Integer> mapSizeMenu;
    @FXML
    TextField nameField;
    @FXML
    TextField passwordField;
    public VBox mainBox;

    // ------ injections ------ //
    @Inject
    GamesApi gamesApi;
    @Inject
    MapTemplatesApi mapsApi;
    @Inject
    EventListener eventListener;
    @Inject
    Subscriber subscriber;

    // ------ fields ------ //
    private GameDto gameDto;
    int mapRadius;
    int victoryPoints;
    boolean rollSeven = true;
    int startingResources = 0;
    public GameSettingsDto gameSettings;
    String mapTemplate;
    // ------ observables ------ //
    public final ObservableList<MapTemplateDto> maps = FXCollections.observableArrayList();


    @Inject
    public LobbySettingsPopupComponent() {
    }

    @OnRender
    public void render() {
        mapSizeMenu.getItems().addAll(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        // Set values for victory points
        victoryPointsMenu.getItems().addAll(3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15);


        // Set items of selectMapMenu
        subscriber.subscribe(
                mapsApi.getMapTemplates(),
                response -> {
                    if (!response.isSuccessful()) {
                        // Handle error response
                        System.err.println("Failed to load map templates: " + response.errorBody());
                    } else {
                        // Successfully received map templates
                        maps.setAll(response.body());
                        Platform.runLater(() -> mapSelectionMenu.setItems(
                                FXCollections.observableArrayList(
                                        // Set the items of the mapSelectionMenu to the names of the maps
                                        maps.stream().map(MapTemplateDto::name).toList()
                                )
                        ));
                    }
                }
        );
        subscriber.subscribe(eventListener.listen("maps.*.*", MapTemplateDto.class), event -> {
            switch (event.suffix()) {
                case "created" -> maps.add(event.data());
                case "updated" -> maps.replaceAll(g -> g._id().equals(event.data()._id()) ? event.data() : g);
                case "deleted" -> maps.removeIf(g -> g._id().equals(event.data()._id()));
            }
        });
    }

    @FXML
    public void handleMapSizeRadioButton() {
        // Enable map size menu and disable map selection menu
        mapSizeMenu.setDisable(false);
        mapSelectionMenu.setDisable(true);
        // Set the mapSizeRadioButton to be selected
        mapSelectRadioButton.setSelected(false);
        if (!mapSizeRadioButton.isSelected() && !mapSelectRadioButton.isSelected()) {
            // If neither radio button is selected, default to mapSizeRadioButton
            mapSelectRadioButton.setSelected(true);
            mapSizeRadioButton.setSelected(false);
            // Disable map size menu and enable map selection menu
            mapSizeMenu.setDisable(true);
            mapSelectionMenu.setDisable(false);
        }
    }

    @FXML
    public void handleMapSelectRadioButton() {
        // Enable map selection menu and disable map size menu
        mapSizeMenu.setDisable(true);
        mapSelectionMenu.setDisable(false);
        // Set the mapSelectRadioButton to be selected
        mapSizeRadioButton.setSelected(false);
        if (!mapSizeRadioButton.isSelected() && !mapSelectRadioButton.isSelected()) {
            // If neither radio button is selected, default to mapSelectRadioButton
            mapSizeRadioButton.setSelected(true);
            mapSelectRadioButton.setSelected(false);
            // Disable map selection menu and enable map size menu
            mapSelectionMenu.setDisable(true);
            mapSizeMenu.setDisable(false);
        }
    }

    @FXML
    public void handleMapSelection() {
        String selectedMapName = mapSelectionMenu.getValue();
        if (selectedMapName != null) {
            // Update game settings with the selected map template
            MapTemplateDto selectedMapDto = maps.stream()
                    .filter(m -> m.name().equals(selectedMapName))
                    .findFirst()
                    .orElse(null);
            if (selectedMapDto != null) {
                mapTemplate = selectedMapDto._id();
                // Update the gameSettings with the selected map template
                gameSettings = new GameSettingsDto(mapRadius, victoryPoints, mapTemplate, rollSeven, startingResources);
            }
        }
    }


    @FXML
    public void handleVictoryPointsSelection() {
        // Get the selected value from the victoryPointsMenu
        Integer selectedValue = victoryPointsMenu.getValue();
        if (selectedValue != null) {
            // Update game settings with the selected victory points
            this.victoryPoints = selectedValue;
        }
    }

    @FXML
    public void handleMapSizeSelection() {
        // Get the selected value from the mapSizeMenu
        Integer selectedValue = mapSizeMenu.getValue();
        if (selectedValue != null) {
            // Update game settings with the selected map radius
            this.mapRadius = selectedValue;
        }
    }

    public void setGameDto(GameDto gameDto) {
        this.gameDto = gameDto;
        // If gameSettings is null, initialize it with the current gameDto settings
        if (gameSettings == null) {
            mapRadius = gameDto.settings().mapRadius();
            victoryPoints = gameDto.settings().victoryPoints();
            mapTemplate = gameDto.settings().mapTemplate();
            rollSeven = gameDto.settings().roll7();
            startingResources = gameDto.settings().startingResources();
            gameSettings = gameDto.settings();

        }
        if (gameDto.settings().mapTemplate() != null) {
            // If a map template is set in the gameDto, select the map selection radio button
            mapSelectRadioButton.setSelected(true);
            mapSelectionMenu.setDisable(false);
            mapSizeRadioButton.setSelected(false);
            mapSizeMenu.setDisable(true);
            // Set the selected map template based on the gameDto
            MapTemplateDto selectedMapDto = maps.stream()
                    .filter(m -> m._id().equals(gameDto.settings().mapTemplate()))
                    .findFirst()
                    .orElse(null);
            if (selectedMapDto != null) {
                // Set the map template name in the selection menu
                String mapTemplateName = selectedMapDto.name();
                mapSelectionMenu.setValue(mapTemplateName);
            }
        } else {
            // If map template is not found, let the radio button of map radius menu be selected
            mapSelectRadioButton.setSelected(false);
            mapSelectionMenu.setDisable(true);
            mapSizeRadioButton.setSelected(true);
            mapSizeMenu.setDisable(false);
        }
        // Set the map size and victory points in the menus to the values picked beforehand
        mapSizeMenu.setValue(gameDto.settings().mapRadius());
        victoryPointsMenu.setValue(gameDto.settings().victoryPoints());

        nameField.clear();
        passwordField.clear();
    }

    @FXML
    public void onApply() {
        if (!mapSelectionMenu.isDisabled() && mapTemplate == null) {
            // If the map selection is enabled, ensure a map is selected
            Label content = new Label("Please select a map template to create a game.");
            content.setStyle("-fx-font-family: 'Ravie'; -fx-font-size: 10px; ; -fx-text-fill: red;");

            PopOver popOver = new PopOver(content);
            popOver.setDetachable(false);
            popOver.setArrowLocation(PopOver.ArrowLocation.BOTTOM_CENTER);
            popOver.setAutoHide(true);

            popOver.show(applyButton);
            // Hide the popover after a delay
            PauseTransition delay = new PauseTransition(Duration.seconds(2));
            delay.setOnFinished(e -> popOver.hide());
            delay.play();
            return;
        }

        String newName = nameField.getText().isBlank() ? null : nameField.getText();
        String newPassword = passwordField.getText().isBlank() ? null : passwordField.getText();

        this.gameSettings = new GameSettingsDto(mapRadius, victoryPoints, mapTemplate, rollSeven, startingResources);

        // Set the default value of the map radius if another value for the map radius has not been selected
        // This is necessary because when a custom map is selected but then the map size radio button is selected,
        // but the handleMapSizeSelection method is not called, and the custom map is not set to null
        if (mapSizeRadioButton.isSelected() && !mapSelectRadioButton.isSelected()) {
            gameSettings = new GameSettingsDto(mapSizeMenu.getValue(), victoryPoints, null, rollSeven, startingResources);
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

    @OnDestroy
    public void destroy() {
        // Clean up resources or subscriptions if necessary
        if (subscriber != null) {
            // Clear the subscriber to stop listening to events
            subscriber.dispose();
        }
        if (eventListener != null) {
            // Clear the event listener to stop receiving events
            eventListener.close();
        }
        // Clear the maps list to free memory
        maps.clear();
    }

}
