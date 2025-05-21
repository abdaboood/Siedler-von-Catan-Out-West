package de.uniks.stp25.component;

import de.uniks.stp25.App;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;

import javax.inject.Inject;

@Component(view = "GameListJoinGame.fxml")
public class GameListJoinGameComponent extends StackPane{
    @FXML
    PasswordField lobbyPasswordField;
    public StackPane rootPane;
    public StackPane container;
    public VBox gameBox;
    @SubComponent
    @Inject
    GameRoomComponent
            gameRoomCom;

    @Inject
    App app;


    @Inject
    public GameListJoinGameComponent() {}

    public void returnToGameList() {
        gameBox.setDisable(false);
        gameBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }

    public void joinGame() {
        //TODO: implement join game logic

        // disable gameBox and add blur effect
        gameBox.setDisable(false);
        gameBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
        // show game room
        gameRoomCom.container = this.container;
        //this.container.getChildren().clear();
        this.container.getChildren().add(gameRoomCom);
    }

    public String getTitle() {return "";}

    public void destroy() {}

    public void setup() {}
}
