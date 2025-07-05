package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.PersistenceService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.UserSettings;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.util.Pair;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.Map;
import java.util.function.Consumer;

@Component(view = "MainScreenSettings.fxml")
public class MainScreenSettingsComponent extends StackPane {

    public StackPane rootPane;
    @FXML
    public Button applyButton;
    @FXML
    public Button discardButton;
    @FXML
    public CheckBox rollTimeEnabledCheckBox;
    @FXML
    public Slider rollTimeSettingsSlider;
    @FXML
    public CheckBox buildTimeEnabledCheckbox;
    @FXML
    public Slider buildTimeSettingsSlider;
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
    private final CompositeDisposable disposables = new CompositeDisposable();
    private UserSettings userSettings;
    private PersistenceService persistenceService;


    @Inject
    public MainScreenSettingsComponent() {
        // Default constructor
    }

    @OnInit
    public void init() {
        userSettings = tokenStorage.getUserSettings();
        persistenceService = tokenStorage.getPersistenceService();
    }

    @OnRender
    public void render() {
        String currentAvatarPath = tokenStorage.getAvatar();

        avatarPreview.setImage(new Image(currentAvatarPath));

        applyButton.setOnAction(this::applyChanges);
        discardButton.setOnAction(this::discardChanges);
        avatarPreview.setOnMouseClicked(this::openAvatarSelector);

        // enable/disable timer
        rollTimeSettingsSlider.disableProperty().bind(rollTimeEnabledCheckBox.selectedProperty().not());
        buildTimeSettingsSlider.disableProperty().bind(buildTimeEnabledCheckbox.selectedProperty().not());

        // apply static user settings
        rollTimeSettingsSlider.setMin(userSettings.MIN_ROLL_TIME);
        rollTimeSettingsSlider.setMax(userSettings.MAX_ROLL_TIME);

        buildTimeSettingsSlider.setMin(userSettings.MIN_BUILD_TIME);
        buildTimeSettingsSlider.setMax(userSettings.MAX_BUILD_TIME);

        // apply dynamic user settings
        applyDynamicUserSettings();
    }

    private void applyDynamicUserSettings() {
        rollTimeEnabledCheckBox.setSelected(userSettings.isRollTimeIsEnabled());
        buildTimeEnabledCheckbox.setSelected(userSettings.isBuildTimeIsEnabled());

        rollTimeSettingsSlider.setValue(userSettings.getRollTime());
        buildTimeSettingsSlider.setValue(userSettings.getBuildTime());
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
        tokenStorage.setAvatar(avatar.getKey());
    }

    public void applyChanges(ActionEvent actionEvent) {
        String username = usernameField.getText();
        String firstPassword = firstPasswordField.getText();
        String secondPassword = secondPasswordField.getText();
        String errorMessage = "";

        // validate password
        if (firstPassword.equals(secondPassword)) {
            if (!firstPassword.isEmpty()) {
                errorMessage += authService.passwordIsValid(firstPassword);
            }
        } else {
            errorMessage += "Password not repeated correctly\n";
        }

        // values of empty fields will not be changed
        if (username.isEmpty()) {
            username = null;
        }
        if (firstPassword.isEmpty()) {
            firstPassword = null;
        }
        System.out.println(errorMessage);

        if (errorMessage.isEmpty()) {
            disposables.add(usersApi.patchUser(tokenStorage.getUserId(), username, null, avatar, firstPassword).subscribe(response -> {

            }, throwable -> {
                createLabel(throwable.getMessage(), applyButton);
                throwable.printStackTrace();
            }));

            // disable mainBox and add blur effect
            if (mainController != null) {
                mainController.applyGlobalBlur(false);
            }
            if (parentPane != null) {
                parentPane.getChildren().remove(this);
            }
        } else {
            createLabel(errorMessage, applyButton);
        }

        updateUserSettings();
    }

    private void updateUserSettings() {
        // update settings
        userSettings.setRollTimeIsEnabled(rollTimeEnabledCheckBox.isSelected());
        userSettings.setRollTime((int) rollTimeSettingsSlider.getValue());

        userSettings.setBuildTimeIsEnabled(buildTimeEnabledCheckbox.isSelected());
        userSettings.setBuildTime((int) buildTimeSettingsSlider.getValue());

        // save in local file
        persistenceService.saveUserSettings(userSettings);
    }

    private void createLabel(String result, Button button) {
        Label label = new Label(result);
        label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        label.getStyleClass().add("errorMessage");
        PopOver pop = new PopOver(label);
        pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
        pop.setTitle("Sign Up Failed");
        safeShowPopOver(pop, button);
    }

    public void safeShowPopOver(PopOver pop, Button button) {
        Platform.runLater(() -> {
            if (button.getScene() != null && button.localToScreen(button.getBoundsInLocal()) != null) {
                pop.show(button);
            } else {
                // Noch etwas später versuchen
                Platform.runLater(() -> {
                    if (button.getScene() != null && button.localToScreen(button.getBoundsInLocal()) != null) {
                        pop.show(button);
                    }
                });
            }
        });
    }

    public void discardChanges(ActionEvent actionEvent) {
        // clear unused values
        applyDynamicUserSettings();
        firstPasswordField.clear();
        ndVisiblePasswordField.clear();
        secondPasswordField.clear();
        stVisiblePasswordField.clear();
        usernameField.clear();
        avatarPreview.setImage(new Image(tokenStorage.getAvatar()));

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

        disposables.dispose();
    }

}
