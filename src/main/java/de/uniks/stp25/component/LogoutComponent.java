package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.MediaProvider;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;

@Component(view = "Logout.fxml")
public class LogoutComponent extends StackPane {
    @Inject
    MediaProvider mediaProvider;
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
        if (mediaProvider.isTest()) {
            app.show("/welcomeScreen");
        } else {
            authService.logout(
                    forget,
                    () -> Platform.runLater(() -> app.show("/welcomeScreen")),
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
}
