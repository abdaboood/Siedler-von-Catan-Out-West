package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import io.reactivex.rxjava3.disposables.Disposable;
import jakarta.websocket.OnClose;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnDestroy;

import javax.inject.Inject;

@Component(view = "GameListJoinGame.fxml")
public class JoinGameComponent extends StackPane {
    @FXML
    public PasswordField lobbyPasswordField;
    public StackPane rootPane;
    public StackPane container;
    public VBox gameBox;

    public GameDto gameDto;

    @SubComponent
    @Inject
    public GameRoomComponent gameRoomCom;
    @Inject
    public PioneersApiService pioneersApiService;
    public Disposable joinGameSubscription;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    App app;


    @Inject
    public JoinGameComponent() {
    }

    public void returnToGameList() {
        gameBox.setDisable(false);
        gameBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }

    public void joinGame() {
        //TODO: implement join game button logic

        String password = lobbyPasswordField.getText();
        joinGameSubscription = gameMembersApi.joinGame(gameDto._id(), password).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    // disable gameBox and add blur effect
                    gameBox.setDisable(false);
                    gameBox.setEffect(null);
                    this.rootPane.getChildren().remove(this);
                    // show game room
                    gameRoomCom.setItem(gameDto);
                    gameRoomCom.container = this.container;
                    gameRoomCom.gameDto = gameDto;
                    this.container.getChildren().add(gameRoomCom);
                });
            } else {
                //in case of a failure broadcast the servers error message
                assert response.errorBody() != null;
                String errorMessage = response.errorBody().string();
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
