package de.uniks.stp25.component;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;

@Component(view = "GameListJoinGame.fxml")
public class GameListJoinGameComponent extends StackPane{
    @FXML
    PasswordField lobbyPasswordField;
    public StackPane rootPane;
    public VBox gameBox;


    @Inject
    public GameListJoinGameComponent() {}

    public void returnToGameList() {
        gameBox.setDisable(false);
        gameBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }

    public void joinGame() {
        //TODO: implement join game logic
    }

    public String getTitle() {return "";}

    public void destroy() {}

    public void setup() {}
}
