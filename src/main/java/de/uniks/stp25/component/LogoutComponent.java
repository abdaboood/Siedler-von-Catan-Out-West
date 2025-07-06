package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.util.Constants;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;

import javax.inject.Inject;

import static de.uniks.stp25.service.sound.enums.SoundEffect.LOGOUT;

@Component(view = "Logout.fxml")
public class LogoutComponent extends StackPane {
    public StackPane parentPane;
    public VBox contentBox;
    public Region mainRoot;
    @FXML
    Button logoutButtonPopup;
    @FXML
    Button returnButton;
    @FXML
    CheckBox forgetMeCheckBox;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    App app;
    @Inject
    AuthService authService;
    @Inject
    SoundService soundService;
    public MainScreenController mainController;


    @Inject
    public LogoutComponent() {
    }

    @FXML
    public void initialize() {
        logoutButtonPopup.setOnAction(event -> handleLogout());
        returnButton.setOnAction(event -> returnToApp());
    }

    @FXML
    private void handleLogout() {
        boolean forget = forgetMeCheckBox.isSelected();
        if (!Constants.isRunningInCI()) {
            if (forget) {
                tokenStorage.removeRefreshToken();
            }
            if (soundService != null) {
                try {
                    soundService.play(LOGOUT);
                } catch (Exception e) {
                    System.err.println("Fehler beim Abspielen des Sounds: " + e);
                }
            }
            app.show("/welcomeScreen");
        } else {
            authService.logout(
                    forget,
                    () -> Platform.runLater(
                            () -> {
                                if (soundService != null) {
                                    try {
                                        soundService.play(LOGOUT);
                                    } catch (Exception e) {
                                        System.err.println("Fehler beim Abspielen des Sounds: " + e);
                                    }
                                }
                                app.show("/welcomeScreen");
                            }),
                    error -> Platform.runLater(() -> System.out.println("Error"))
            );
        }
    }

    @FXML
    private void returnToApp() {
        if (parentPane != null) {
            parentPane.getChildren().remove(this);
        }
        if (mainController != null) {
            mainController.applyGlobalBlur(false);
        }
    }

    @OnDestroy
    public void destroy() {
        if (logoutButtonPopup != null) {
            logoutButtonPopup.setOnAction(null);
        }
        if (returnButton != null) {
            returnButton.setOnAction(null);
        }

        parentPane = null;
        mainController = null;
    }

}