package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Pair;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.Map;
import java.util.function.Consumer;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "MainScreenSettings.fxml")
public class  MainScreenSettingsComponent extends StackPane {

    public StackPane rootPane;
    @FXML
    public Button applyButton;
    @FXML
    public Button discardButton;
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
    @Inject
    App app;
    @Inject
    Subscriber subscriber;
    @Inject
    UsersApi usersApi;

    public MainScreenController mainController;
    public StackPane parentPane;
    private String avatar;

    @Inject
    public MainScreenSettingsComponent() {
    }

    @OnRender
    public void render() {

        String currentAvatarPath = tokenStorage.getAvatar();

        avatarPreview.setImage(new Image(currentAvatarPath));

        applyButton.setOnAction(this::applyChanges);
        discardButton.setOnAction(this::discardChanges);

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

    @OnRender
    public void renderAvatarSelector() {
        avatarPreview.setOnMouseClicked(this::openAvatarSelector);
    }

    private void openAvatarSelector(MouseEvent mouseEvent) {
        parentPane.getChildren().add(
                app.initAndRender("/avatarSelector", Map.of(
                                "selectAvatar", (Consumer<Pair<String, Image>>) this::handleSelectAvatar,
                                "container", parentPane),
                        subscriber)
        );
    }

    private void handleSelectAvatar(Pair<String, Image> avatar) {
        this.avatar = avatar.getKey();
        avatarPreview.setImage(avatar.getValue());
    }

    public void applyChanges(ActionEvent actionEvent) {
        String username = usernameField.getText();
        String firstPassword = firstPasswordField.getText();
        String secondPassword = secondPasswordField.getText();
        // Check if the password fields are not empty and match
        boolean validEntry = authService.isValid(username, firstPassword, secondPassword);
        if (avatar != null && validEntry) {
            System.out.println("Valid entries");
            usersApi.patchUser(tokenStorage.getUserId(), username, null, avatar, firstPassword);
        }


        // disable mainBox and add blur effect
        if (mainController != null) {
            mainController.applyGlobalBlur(false);
        }
        if (parentPane  != null) {
            parentPane .getChildren().remove(this);
        }
    }

    public void discardChanges(ActionEvent actionEvent) {
        if (mainController != null) {
            mainController.applyGlobalBlur(false);
        }
        if (parentPane  != null) {
            parentPane .getChildren().remove(this);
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
    public void destroy() {
        // Clear all field values
        if( usernameField != null) {
            usernameField.setText("");
            usernameField.setManaged(false);
            usernameField.setVisible(false);
            usernameField.clear();
        }
        if( firstPasswordField != null) {
            firstPasswordField.setText("");
            firstPasswordField.setManaged(false);
            firstPasswordField.setVisible(false);
            firstPasswordField.clear();
        }
        if( secondPasswordField != null) {
            secondPasswordField.setText("");
            secondPasswordField.setManaged(false);
            secondPasswordField.setVisible(false);
            secondPasswordField.clear();
        }
        if( stVisiblePasswordField != null) {
            stVisiblePasswordField.setText("");
            stVisiblePasswordField.setManaged(false);
            stVisiblePasswordField.setVisible(false);
            stVisiblePasswordField.clear();
        }
        if( ndVisiblePasswordField != null) {
            ndVisiblePasswordField.setText("");
            ndVisiblePasswordField.setManaged(false);
            ndVisiblePasswordField.setVisible(false);
            ndVisiblePasswordField.clear();
        }
        if( avatarPreview != null) {
            avatarPreview.setImage(null);
            avatarPreview.setManaged(false);
            avatarPreview.setVisible(false);
        }
        if( showPasswordCheckBox != null) {
            showPasswordCheckBox.setSelected(false);
            showPasswordCheckBox.setManaged(false);
            showPasswordCheckBox.setVisible(false);
        }

        if(mainController != null) {
            // Remove references
            mainController = null;
        }
        if(parentPane != null) {
            parentPane = null;
        }
        if(avatarPreview != null) {
        // Optional: Reset avatar preview
        avatarPreview.setImage(null);
        }
    }

}
