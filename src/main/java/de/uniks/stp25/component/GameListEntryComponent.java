package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

@Component(view = "GameListEntry.fxml")
public class GameListEntryComponent extends HBox implements ReusableItemComponent<GameDto> {
    @FXML
    Label lobbyNameLabel;
    @FXML
    Label hostLabel;
    @FXML
    Label playersCountLabel;
    public StackPane rootPane;
    public VBox gameBox;
    public StackPane container;
    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    TokenStorage tokenStorage;

    @SubComponent
    @Inject
    JoinGameComponent joinGameCom;
    GameDto game;

    @Inject
    public GameListEntryComponent() {
    }

    public void joinGame() {
        //// TODO: pass rootPane, gameBox and container from GameListComponent to this
        /// schaue dir an, wie die Liste der Spieleinträge in der GameListComponent gerendert wurde. Jeder Eintrag
        /// ist ein GameListEntryComponent.
        joinGameCom.rootPane = this.rootPane;
        joinGameCom.gameBox = this.gameBox;
        // pass the container to the gameListJoinGameCom
        joinGameCom.container = this.container;
        //pass the gameId
        joinGameCom.gameDto = this.game;

        gameBox.setDisable(true);
        gameBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(joinGameCom);
    }

    @Override
    public void setItem(@NotNull GameDto gameDto) {
        // get userName with ownerId
        pioneersApiService.getUser(tokenStorage.getAccessToken(), gameDto.owner()).subscribe(userResponse -> {
            if (userResponse.isSuccessful()) {
                Platform.runLater(() -> {
                    hostLabel.setText(userResponse.body().name());
                });
            } else {
                String errorMessage = userResponse.errorBody().string();
                JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println(message);
            }
        }, throwable -> {
            throwable.printStackTrace();
        });

        lobbyNameLabel.setText(gameDto.name());
        playersCountLabel.setText(String.valueOf(gameDto.members()));

        // set game for joining game
        this.game = gameDto;
    }
}
