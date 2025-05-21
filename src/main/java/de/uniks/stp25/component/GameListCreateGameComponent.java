package de.uniks.stp25.component;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;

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


    public String getTitle() {
        return "";
    }

    public void destroy() {
    }

}