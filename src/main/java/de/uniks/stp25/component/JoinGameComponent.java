package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.service.GameService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import io.reactivex.rxjava3.disposables.Disposable;
import jakarta.websocket.OnClose;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;

import javax.inject.Inject;
import java.util.Map;
import java.util.Objects;

import static de.uniks.stp25.service.sound.enums.SoundEffect.JOIN_GAME;

@Component(view = "GameListJoinGame.fxml")
public class JoinGameComponent extends StackPane {
    @FXML
    public PasswordField lobbyPasswordField;
    @FXML
    public StackPane rootPane;
    public StackPane container;
    public VBox gameBox;

    public UserDto userDto;
    public GameDto gameDto;

    @Inject
    TokenStorage tokenStorage;

    @Inject
    public GroupMemberList groupMemberList;
    public Disposable joinGameSubscription;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    App app;
    @Inject
    public GameService gameService;
    @Inject
    SoundService soundService;


    @Inject
    public JoinGameComponent() {
    }

    @FXML
    private void initialize() {
        // 1) Rectangle-Clip anlegen
        Rectangle clip = new Rectangle();
        // hier: arcWidth/arcHeight = 2×Radius
        clip.setArcWidth(50);
        clip.setArcHeight(50);

        // 2) Clip-Größe an die Pane binden (für dynamische Größe)
        clip.widthProperty().bind(rootPane.widthProperty());
        clip.heightProperty().bind(rootPane.heightProperty());

        // 3) Clip auf die Pane anwenden
        rootPane.setClip(clip);
    }

    public void returnToGameList() {
        gameBox.setDisable(false);
        gameBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }

    public void joinGame() {
        //TODO: implement join game button logic

        String password = lobbyPasswordField.getText();
        joinGameSubscription = gameMembersApi.joinGame(gameDto._id(), password, "null").subscribe(response -> {
            if (response.isSuccessful()) {
                //switch to lobby
                Platform.runLater(this::showGameScreen);
            } else {
                //in case of a failure broadcast the servers error message
                String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();

                Label label = new Label(message);
                label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                label.getStyleClass().add("errorMessage");
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                pop.setTitle("Join Game Failed");
                Platform.runLater(() -> pop.show(lobbyPasswordField));
            }
        }, Throwable::printStackTrace);
    }

    private void showGameScreen() {
        this.rootPane.getChildren().remove(this);

        groupMemberList.setItem(gameDto);
        groupMemberList.container = this.container;
        groupMemberList.gameDto = gameDto;
        groupMemberList.userDto = userDto;
        tokenStorage.setGameId(gameDto._id());
        app.setGroupMemberList(groupMemberList);

        // opens the LobbyScreen of the joined game
        if (soundService != null) {
            try {
                soundService.play(JOIN_GAME);
            } catch (Exception e) {
                System.err.println("Fehler beim Abspielen des Sounds: " + e);
            }
        }
        app.show("/lobbyScreen", Map.of("activeGame", Objects.requireNonNull(gameDto)));
    }

    public String getTitle() {
        return "";

    }

    @OnDestroy
    public void destroy() {
        if (joinGameSubscription != null && !joinGameSubscription.isDisposed()) {
            joinGameSubscription.dispose();
        }

        // Also make sure any UI artifacts are removed
        Platform.runLater(() -> {
            if (rootPane != null) {
                rootPane.getChildren().remove(this);
            }
        });
    }


    @OnClose
    public void onClose() {
        lobbyPasswordField.clear();
    }

}
