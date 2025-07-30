package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.MapTemplatesApi;
import de.uniks.stp25.api.dto.GameSettingsDto;
import de.uniks.stp25.api.dto.MapTemplateDto;
import de.uniks.stp25.service.GameService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import jakarta.websocket.OnClose;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.Map;
import java.util.Objects;

import static de.uniks.stp25.service.sound.enums.SoundEffect.CREATE_GAME;

@Component(view = "GameListCreateGame.fxml")
public class GameListCreateGameComponent extends StackPane {

    // ------ fxml objects ------ //
    @FXML
    public CheckBox showPasswordCheckBox;
    @FXML
    public TextField visiblePasswordField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public TextField gameNameField;
    @FXML
    public ComboBox<Integer> mapSizeMenu;
    @FXML
    public Button createButton;
    @FXML
    public Button returnButton;
    @FXML
    public ComboBox<Integer> victoryPointsMenu;
    public VBox gameBox;
    @FXML
    public StackPane rootPane;
    public StackPane container;
    @FXML
    public RadioButton mapSelectRadioButton;
    @FXML
    public ComboBox<String> selectMapMenu;
    @FXML
    public RadioButton mapSizeRadioButton;


    // ------ injections ------ //
    @Inject
    TokenStorage tokenStorage;
    @Inject
    public GameService gameService;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    public GroupMemberList groupMemberList;
    @Inject
    public GamesApi gamesApi;
    @Inject
    App app;
    @Inject
    Subscriber subscriber;
    @Inject
    public MapTemplatesApi mapsApi;
    @Inject
    EventListener eventListener;
    @Inject
    SoundService soundService;

    // ------ fields ------ //
    // Default values
    int mapRadius = 2;
    int victoryPoints = 10;

    public String mapTemplate = null;
    boolean rollSeven = true;
    int startingResources = 0;
    public GameSettingsDto gameSettings = new GameSettingsDto(mapRadius, victoryPoints, null, true, startingResources);
    // ------ observables ------ //
    public final ObservableList<MapTemplateDto> maps = FXCollections.observableArrayList();
    // ------- subscriptions ------ //
    public final CompositeDisposable subscriptions = new CompositeDisposable();

    @Inject
    public GameListCreateGameComponent() {
    }

    public void returnToGameList() {
        gameBox.setDisable(false);
        gameBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }

    @OnRender
    public void render() {
        mapSizeMenu.getItems().addAll(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        mapSizeMenu.setValue(2); // Default value
        // Set values for victory points
        victoryPointsMenu.getItems().addAll(3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15);
        victoryPointsMenu.setValue(10); // Default value

        Disposable passwordSub = gameService.getCreateGamePasswordErrorObserver().subscribe(result -> {
            Label label = new Label(result);
            label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
            label.getStyleClass().add("errorMessage");
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            pop.setTitle("Create Game Failed");
            Platform.runLater(() -> pop.show(passwordField));
        });

        Disposable usernameSub = gameService.getCreateGameUsernameErrorObserver().subscribe(result -> {
            Label label = new Label(result);
            label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
            label.getStyleClass().add("errorMessage");
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
            pop.setTitle("Create Game Failed");
            Platform.runLater(() -> pop.show(gameNameField));
        });

        subscriptions.addAll(passwordSub, usernameSub);

        // Set items of selectMapMenu
        subscriber.subscribe(
                mapsApi.getMapTemplates(),
                response -> {
                    if (!response.isSuccessful()) {
                        // Handle error response
                        System.err.println("Failed to load map templates: " + response.errorBody());
                    } else {
                        // Successfully loaded map templates
                        maps.setAll(response.body());
                        // Update the ComboBox with map names
                        Platform.runLater(() -> selectMapMenu.setItems(
                                FXCollections.observableArrayList(
                                        // Extract map names from the MapTemplateDto list
                                        maps.stream().map(MapTemplateDto::name).toList()
                                )
                        ));
                    }
                }

        );
        // Subscribe to map template events
        subscriber.subscribe(eventListener.listen("maps.*.*", MapTemplateDto.class), event -> {
            switch (event.suffix()) {
                case "created" -> maps.add(event.data());
                case "updated" -> maps.replaceAll(g -> g._id().equals(event.data()._id()) ? event.data() : g);
                case "deleted" -> maps.removeIf(g -> g._id().equals(event.data()._id()));
            }
        });

        if (!maps.isEmpty()) {
            // Set default value to the first map
            selectMapMenu.setValue(maps.get(0).name());
        }

        // Only let one of the map selection options be active at a time
        selectMapMenu.setDisable(true);

        // Set MapSizeMenu-RadioButton to be selected by default
        mapSizeRadioButton.setSelected(true);

    }

    public void createGame() {
        if (!selectMapMenu.isDisabled() && mapTemplate == null) {
            // If the map selection is enabled, ensure a map is selected
            Label content = new Label("Please select a map template to create a game.");
            content.setStyle("-fx-font-family: 'Ravie'; -fx-font-size: 10px; ; -fx-text-fill: red;");

            // Only show PopOver if the button is attached to a Scene. Important for testing.
            if (createButton != null && createButton.getScene() != null) {
                PopOver popOver = new PopOver(content);
                popOver.setDetachable(false);
                popOver.setArrowLocation(PopOver.ArrowLocation.BOTTOM_CENTER);
                popOver.setAutoHide(true);

                popOver.show(createButton);
                // Automatically hide the PopOver after 2 seconds
                PauseTransition delay = new PauseTransition(Duration.seconds(2));
                delay.setOnFinished(e -> popOver.hide());
                delay.play();
            }
            return;
        }
        // Set the default value of the map radius if another value for the map radius has not been selected
        // This is necessary because when a custom map is selected but then the map size radio button is selected,
        // but the handleMapSizeSelection method is not called, and the custom map is not set to null
        if (mapSizeRadioButton.isSelected() && !mapSelectRadioButton.isSelected()) {
            gameSettings = new GameSettingsDto(mapSizeMenu.getValue(), victoryPoints, null, rollSeven, startingResources);
        }
        if (gameService.isValid(gameNameField.getText(), passwordField.getText())) {
            gamesApi.createGame(gameNameField.getText(), passwordField.getText(), gameSettings, false).subscribe(response -> {
                if (response.isSuccessful()) {
                    Platform.runLater(() -> {
                        // disable gameBox and add blur effect
                        gameBox.setDisable(false);
                        gameBox.setEffect(null);
                        this.rootPane.getChildren().remove(this);

                        groupMemberList.setItem(Objects.requireNonNull(response.body()));
                        groupMemberList.container = this.container;
                        groupMemberList.gameDto = response.body();
                        tokenStorage.setGameId(response.body()._id());
                        app.setGroupMemberList(groupMemberList);

                        // opens the LobbyScreen of the created game
                        if (soundService != null) {
                            try {
                                soundService.play(CREATE_GAME);
                            } catch (Exception e) {
                                System.err.println("Fehler beim Abspielen des Sounds: " + e);
                            }
                        }
                        app.show("/lobbyScreen", Map.of("activeGame", Objects.requireNonNull(response.body())));
                    });
                } else {
                    String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                    gameService.getCreateGamePasswordErrorObserver().onNext(message);
                }
            });
        }
    }

    public void showPassword() {
        boolean show = showPasswordCheckBox.isSelected();

        // Toggle visibility
        visiblePasswordField.setVisible(show);
        visiblePasswordField.setManaged(show);

        passwordField.setVisible(!show);
        passwordField.setManaged(!show);

        // Keep fields in sync
        if (show) {
            visiblePasswordField.setText(passwordField.getText());
        } else {
            passwordField.setText(visiblePasswordField.getText());
        }
    }

    @FXML
    public void handleVictoryPointsSelection() {
        Integer selectedValue = victoryPointsMenu.getValue();
        if (selectedValue != null) {
            // Update game settings with the selected victory points
            victoryPoints = selectedValue;
            gameSettings = new GameSettingsDto(mapRadius, victoryPoints, mapTemplate, rollSeven, startingResources);
        }
    }

    @FXML
    public void handleMapSelection() {
        String selectedMapName = selectMapMenu.getValue();
        if (selectedMapName != null) {
            // Find the MapTemplateDto that matches the selected map name
            MapTemplateDto selectedMapDto = maps.stream()
                    .filter(m -> m.name().equals(selectedMapName))
                    .findFirst()
                    .orElse(null);
            if (selectedMapDto != null) {
                // Set the mapTemplate to the ID of the selected map
                mapTemplate = selectedMapDto._id();
                // Update game settings with the selected map template
                gameSettings = new GameSettingsDto(mapRadius, victoryPoints, mapTemplate, rollSeven, startingResources);
            }
        }
    }

    @FXML
    public void handleMapSizeRadioButton() {
        // Enable mapSizeMenu and disable selectMapMenu
        mapSizeMenu.setDisable(false);
        selectMapMenu.setDisable(true);
        // Ensure mapSizeRadioButton is selected and mapSelectRadioButton is not
        mapSelectRadioButton.setSelected(false);
        // If neither radio button is selected, default to mapSizeRadioButton
        if (!mapSizeRadioButton.isSelected() && !mapSelectRadioButton.isSelected()) {
            mapSelectRadioButton.setSelected(true);
            mapSizeRadioButton.setSelected(false);
            // Enable selectMapMenu and Disable mapSizeMenu
            mapSizeMenu.setDisable(true);
            selectMapMenu.setDisable(false);
        }
    }

    @FXML
    public void handleMapSelectRadioButton() {
        // Enable selectMapMenu and disable mapSizeMenu
        selectMapMenu.setDisable(false);
        mapSizeMenu.setDisable(true);
        // Ensure mapSelectRadioButton is selected and mapSizeRadioButton is not
        mapSizeRadioButton.setSelected(false);
        // If neither radio button is selected, default to mapSelectRadioButton
        if (!mapSizeRadioButton.isSelected() && !mapSelectRadioButton.isSelected()) {
            mapSizeRadioButton.setSelected(true);
            mapSelectRadioButton.setSelected(false);
            // Enable mapSizeMenu and Disable selectMapMenu
            selectMapMenu.setDisable(true);
            mapSizeMenu.setDisable(false);
        }
    }

    @FXML
    public void handleMapSizeSelection() {
        Integer selectedValue = mapSizeMenu.getValue();
        if (selectedValue != null) {
            // Update game settings with the selected map radius
            mapRadius = selectedValue;
            gameSettings = new GameSettingsDto(mapRadius, victoryPoints, null, rollSeven, startingResources);
        }
    }

    @OnDestroy
    public void destroy() {
        subscriptions.dispose();
        subscriptions.clear(); // Disposes all collected subscriptions
        Platform.runLater(() -> {
            if (rootPane != null) {
                rootPane.getChildren().remove(this);
            }
        });
    }

    @OnClose
    public void onClose() {
        // Reset Eingabefelder und UI-Status
        gameNameField.clear();
        passwordField.clear();
        visiblePasswordField.clear();
        showPasswordCheckBox.setSelected(false);

        // UI auf Passwortfeld sichtbar zurücksetzen
        passwordField.setVisible(true);
        passwordField.setManaged(true);
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);
    }
}