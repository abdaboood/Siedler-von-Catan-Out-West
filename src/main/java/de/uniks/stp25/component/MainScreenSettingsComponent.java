package de.uniks.stp25.component;

import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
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
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "MainScreenSettings.fxml")
public class MainScreenSettingsComponent extends StackPane {

    private final Map<String, String> avatarMap = Map.of(
            "Avatar 1", B_PATH,
            "Avatar 2", F_PATH,
            "Avatar 3", L_PATH,
            "Avatar 4", R_PATH,
            "Avatar 5", U_ICON
    );

    public StackPane rootPane;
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
    @Inject
    AuthService authService;
    @Inject
    TokenStorage tokenStorage;

    public MainScreenController mainController;
    public StackPane parentPane;

    @Inject
    public MainScreenSettingsComponent() {
    }

    @OnRender
    public void render() {
        // Initialize the avatar combo box with the keys from the avatarMap
        avatarComboBox.getItems().addAll(avatarMap.keySet());

        String currentAvatarPath = tokenStorage.getAvatar();

        if (Constants.isRunningInCI()) {
            avatarPreview.setImage(null);
        } else {
            avatarPreview.setImage(new Image(currentAvatarPath));
        }
        if (currentAvatarPath != null) {
            for (Map.Entry<String, String> entry : avatarMap.entrySet()) {
                if (entry.getValue().equals(currentAvatarPath)) {
                    avatarComboBox.getSelectionModel().select(entry.getKey());
                    break;
                }
            }
        } else {
            if (Constants.isRunningInCI()) {
                avatarPreview.setImage(null);
            } else {
                avatarPreview.setImage(new Image(QUESTION_PATH));
            }
        }
        // Set the default selected item
//        avatarComboBox.getSelectionModel().selectFirst();
//        // Set the initial avatar preview
//        String defaultPath = avatarMap.get(avatarComboBox.
//                getSelectionModel().
//                getSelectedItem());
//        if (defaultPath != null) {
//            avatarPreview.setImage(new Image(Objects.
//                    requireNonNull(getClass().
//                            getResourceAsStream(defaultPath))));
//        }
    }

    public void updateAvatarPrev() {
        String selected = avatarComboBox.getValue();
        if (selected != null) {
            String path = avatarMap.get(selected);
            if (path != null) {
                avatarPreview.setImage(new Image(path));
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
        boolean validEntry = authService.isValid(username, firstPassword, secondPassword);
        if (avatarPath != null && validEntry) {
            System.out.println("Valid entries");
            //authService.updateUser(username, firstPassword, secondPassword, avatarPath);
        }


        // disable mainBox and add blur effect
        if (mainController != null) {
            mainController.applyGlobalBlur(false);
        }
        if (parentPane != null) {
            parentPane.getChildren().remove(this);
        }
    }

    public void discardChanges() {
        if (mainController != null) {
            mainController.applyGlobalBlur(false);
        }
        if (parentPane != null) {
            parentPane.getChildren().remove(this);
        }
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

    @OnDestroy
    public void destroy() {
        // Clear all field values
        if (usernameField != null) {
            usernameField.setText("");
            usernameField.setManaged(false);
            usernameField.setVisible(false);
            usernameField.clear();
        }
        if (firstPasswordField != null) {
            firstPasswordField.setText("");
            firstPasswordField.setManaged(false);
            firstPasswordField.setVisible(false);
            firstPasswordField.clear();
        }
        if (secondPasswordField != null) {
            secondPasswordField.setText("");
            secondPasswordField.setManaged(false);
            secondPasswordField.setVisible(false);
            secondPasswordField.clear();
        }
        if (stVisiblePasswordField != null) {
            stVisiblePasswordField.setText("");
            stVisiblePasswordField.setManaged(false);
            stVisiblePasswordField.setVisible(false);
            stVisiblePasswordField.clear();
        }
        if (ndVisiblePasswordField != null) {
            ndVisiblePasswordField.setText("");
            ndVisiblePasswordField.setManaged(false);
            ndVisiblePasswordField.setVisible(false);
            ndVisiblePasswordField.clear();
        }
        if (avatarComboBox != null) {
            avatarComboBox.getSelectionModel().clearSelection();
            avatarComboBox.setManaged(false);
            avatarComboBox.setVisible(false);
        }
        if (avatarPreview != null) {
            avatarPreview.setImage(null);
            avatarPreview.setManaged(false);
            avatarPreview.setVisible(false);
        }
        if (showPasswordCheckBox != null) {
            showPasswordCheckBox.setSelected(false);
            showPasswordCheckBox.setManaged(false);
            showPasswordCheckBox.setVisible(false);
        }

        if (mainController != null) {
            // Remove references
            mainController = null;
        }
        if (parentPane != null) {
            parentPane = null;
        }
        if (avatarPreview != null) {
            // Optional: Reset avatar preview
            avatarPreview.setImage(null);
        }
    }

}
