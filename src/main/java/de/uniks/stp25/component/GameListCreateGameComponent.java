package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.dto.GameSettingsDto;
import de.uniks.stp25.service.GameService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import jakarta.websocket.OnClose;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;
import java.util.Map;
import java.util.Objects;

import static de.uniks.stp25.service.sound.enums.SoundEffect.CREATE_GAME;

@Component(view = "GameListCreateGame.fxml")
public class GameListCreateGameComponent extends StackPane {
    public final CompositeDisposable subscriptions = new CompositeDisposable();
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
    // Default values for map radius and victory points
    int mapRadius = 2;
    int victoryPoints = 10;

    //todo-APIv4 - PLEASE FIX this :D
    String dummyTemplate = null;
    boolean dummyBoolean = false;
    int dummyStartingResources = 0;
    public GameSettingsDto gameSettings = new GameSettingsDto(mapRadius, victoryPoints, dummyTemplate, dummyBoolean, dummyStartingResources);
    //todo-APIv4 - PLEASE FIX this :D

    @Inject
    SoundService soundService;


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
    }

    public void createGame() {
        if (gameSettings== null) {
            System.out.println("HELOOOOOOOOo ITS NULL");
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
            //todo-APIv4 - PLEASE FIX this :D
            gameSettings = new GameSettingsDto(mapRadius, victoryPoints, dummyTemplate, dummyBoolean, dummyStartingResources);
            //todo-APIv4 - PLEASE FIX this :D
        }
    }

    @FXML
    public void handleMapSizeSelection() {
        Integer selectedValue = mapSizeMenu.getValue();
        if (selectedValue != null) {
            mapRadius = selectedValue;
            //todo-APIv4 - PLEASE FIX this :D
            gameSettings = new GameSettingsDto(mapRadius, victoryPoints, dummyTemplate, dummyBoolean, dummyStartingResources);
            //todo-APIv4 - PLEASE FIX this :D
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