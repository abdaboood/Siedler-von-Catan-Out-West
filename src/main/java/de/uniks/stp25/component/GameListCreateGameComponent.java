package de.uniks.stp25.component;

import de.uniks.stp25.service.GameService;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;

import javax.inject.Inject;

@Component(view = "GameListCreateGame.fxml")
public class GameListCreateGameComponent extends StackPane {
    @FXML
    CheckBox showPasswordCheckBox;
    @FXML
    TextField visiblePasswordField;
    @FXML
    PasswordField passwordField;
    @FXML
    TextField gameNameField;
    public VBox gameBox;
    public StackPane rootPane;
    public StackPane container;



    @Inject
    GameService gameService;
    @Inject
    @SubComponent
    GameRoomComponent gameRoomCom;

    @Inject
    public GameListCreateGameComponent() {
    }

    public void returnToGameList() {
        gameBox.setDisable(false);
        gameBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }

    public void createGame() {
        //TODO: implement create game logic
        gameService.createGame(
                gameNameField.getText(),
                passwordField.getText()
        );


        // switch to game room
        // disable gameBox and add blur effect
        gameBox.setDisable(false);
        gameBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
        // show game room
        gameRoomCom.container = this.container;
        this.container.getChildren().add(gameRoomCom);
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
}