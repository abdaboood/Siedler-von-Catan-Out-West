package de.uniks.stp25.component;

import de.uniks.stp25.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;
import java.util.Map;
import java.util.Objects;

@Component(view = "MainScreenSettings.fxml")
public class MainScreenSettingsComponent extends StackPane {

    @FXML
    ComboBox<String> avatarComboBox;
    @FXML
    ImageView avatarPreview;
    @FXML
    TextField stVisiblePasswordField;
    @FXML
    PasswordField firstPasswordField;
    @FXML
    TextField ndVisiblePasswordField;
    @FXML
    PasswordField secondPasswordField;
    @FXML
    TextField usernameField;
    @FXML
    CheckBox showPasswordCheckBox;
    public VBox mainBox;
    public StackPane rootPane;

    @Inject
    AuthService authService;


    private final Map<String, String> avatarMap = Map.of(
            "Avatar 1", "/de/uniks/stp25/icons/avatar1.jpg",
            "Avatar 2", "/de/uniks/stp25/icons/Avatar2.jpg"
    );

    @Inject
    public MainScreenSettingsComponent() {
    }

    @OnRender
    public void render() {
        // Initialize the avatar combo box with the keys from the avatarMap
        avatarComboBox.getItems().addAll(avatarMap.keySet());
        // Set the default selected item
        avatarComboBox.getSelectionModel().selectFirst();
        // Set the initial avatar preview
        String defaultPath = avatarMap.get(avatarComboBox.
                getSelectionModel().
                getSelectedItem());
        if (defaultPath != null) {
            avatarPreview.setImage(new Image(Objects.
                    requireNonNull(getClass().
                            getResourceAsStream(defaultPath))));
        }
    }

    public void updateAvatarPrev() {
        String selected = avatarComboBox.getValue();
        if (selected != null) {
            String path = avatarMap.get(selected);
            if (path != null) {
                avatarPreview.setImage(new Image(Objects.
                        requireNonNull(getClass().
                                getResourceAsStream(path))));
            }
        }
    }

    public void applyChanges() {
        String username = usernameField.getText();
        String firstPassword = firstPasswordField.getText();
        String secondPassword = secondPasswordField.getText();
        String avatar = avatarComboBox.getValue();
        String avatarPath = avatarMap.get(avatar);
        // Check if the password fields are not empty and match
        boolean validEntry =  authService.isValid(username, firstPassword, secondPassword);
        if (avatarPath != null && validEntry) {
            System.out.println("Valid entries");
            //authService.updateUser(username, firstPassword, secondPassword, avatarPath);
        }


        // disable mainBox and add blur effect
        mainBox.setDisable(false);
        mainBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }

    public void discardChanges() {
        mainBox.setDisable(false);
        mainBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }

    public void showPassword() {
        boolean show = showPasswordCheckBox.isSelected();

        // Toggle visibility
        stVisiblePasswordField.setVisible(show);
        stVisiblePasswordField.setManaged(show);

        ndVisiblePasswordField.setVisible(show);
        ndVisiblePasswordField.setManaged(show);

        firstPasswordField.setVisible(!show);
        firstPasswordField.setManaged(!show);

        secondPasswordField.setVisible(!show);
        secondPasswordField.setManaged(!show);

        // Keep fields in sync
        if (show) {
            stVisiblePasswordField.setText(firstPasswordField.getText());
            ndVisiblePasswordField.setText(secondPasswordField.getText());
        } else {
            firstPasswordField.setText(stVisiblePasswordField.getText());
            secondPasswordField.setText(ndVisiblePasswordField.getText());
        }
    }

}
