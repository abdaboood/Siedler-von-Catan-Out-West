package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;

import javax.inject.Inject;

@Component(view = "GameListJoinGame.fxml")
public class JoinGameComponent extends StackPane {
    @FXML
    PasswordField lobbyPasswordField;
    public StackPane rootPane;
    public StackPane container;
    public VBox gameBox;

    public GameDto gameDto;

    @SubComponent
    @Inject
    GameRoomComponent
            gameRoomCom;

    @Inject
    App app;
    @Inject
    PioneersApiService pioneersApiService;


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

        pioneersApiService.joinGame(gameDto._id(), lobbyPasswordField.getText()).subscribe(response -> {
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
                String errorMessage = response.errorBody().string();
                JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();

                Label label = new Label(message);
                label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                label.getStyleClass().add("errorMessage");
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                pop.setTitle("Join Game Failed");
                Platform.runLater(() -> {
                    pop.show(lobbyPasswordField);
                });
            }
        }, throwable -> {
            throwable.printStackTrace();
        });
    }

    public String getTitle() {
        return "";
    }

    public void destroy() {
    }

    public void setup() {
    }
}
