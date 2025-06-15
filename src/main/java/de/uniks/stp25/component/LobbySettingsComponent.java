package de.uniks.stp25.component;

import jakarta.websocket.OnClose;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;

import javax.inject.Inject;

@Component(view = "LobbySettings.fxml")
public class LobbySettingsComponent extends StackPane {

    @FXML
    public CheckBox showPasswordCheckBox;
    public VBox lobbyBox;
    public StackPane rootPane;
    @FXML
    PasswordField passwordField;
    @FXML
    TextField visiblePasswordField;
    @FXML
    TextField gameNameField;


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

    @OnDestroy
    public void destroy() {
        // Remove this component from its parent container
        if (rootPane != null) {
            rootPane.getChildren().remove(this);
        }

        // Reset styling or disable state in parent (if any was applied)
        if (lobbyBox != null) {
            lobbyBox.setDisable(false);
            lobbyBox.setEffect(null);
        }

        if( showPasswordCheckBox != null) {
            showPasswordCheckBox.setOnAction(null);
            showPasswordCheckBox.setSelected(false);
            showPasswordCheckBox.setVisible(false);
            showPasswordCheckBox.setManaged(false);
            showPasswordCheckBox = null;
        }
    }

    @OnClose
    public void onClose() {
        passwordField.clear();
        visiblePasswordField.clear();
        showPasswordCheckBox.setSelected(false);
        showPassword();

        gameNameField.clear();

        this.requestFocus();
    }
}
