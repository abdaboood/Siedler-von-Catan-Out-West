package de.uniks.stp25.component;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;

@Component(view = "LobbySettings.fxml")
public class LobbySettingsComponent extends StackPane {

    @FXML
    PasswordField passwordField;
    @FXML
    TextField visiblePasswordField;
    @FXML
    TextField gameNameField;
    @FXML
    CheckBox showPasswordCheckBox;

    public VBox lobbyBox;
    public StackPane rootPane;


    @Inject
    public LobbySettingsComponent() {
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

    public void applyChanges() {
    }

    public void discardChanges() {
        lobbyBox.setDisable(false);
        lobbyBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }
}
