package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.UsersApi;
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
    public Label lobbyNameLabel;
    @FXML
    public Label hostLabel;
    @FXML
    public Label playersCountLabel;
    public StackPane rootPane;
    public VBox gameBox;
    public StackPane container;
    @Inject
    public PioneersApiService pioneersApiService;
    @Inject
    public UsersApi usersApi;
    @Inject
    public TokenStorage tokenStorage;

    @SubComponent
    @Inject
    public JoinGameComponent joinGameCom;
    GameDto game;

    @Inject
    public GameListEntryComponent() {
    }

    public void joinGame() {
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
        String accessToken = tokenStorage.getAccessToken();
        usersApi.getUser(accessToken, gameDto.owner()).subscribe(userResponse -> {
            if (userResponse.isSuccessful()) {
                Platform.runLater(() -> {
                    assert userResponse.body() != null;
                    hostLabel.setText(userResponse.body().name());
                });
            }
            //if the error-message is needed
            //else {
            //    assert userResponse.errorBody() != null;
            //    String errorMessage = userResponse.errorBody().string();
            //    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
            //    String message = error.get("message").getAsString();
            //}
        }, Throwable::printStackTrace);

        lobbyNameLabel.setText(gameDto.name());
        playersCountLabel.setText(String.valueOf(gameDto.members()));

        // set game for joining game
        this.game = gameDto;
    }
}

