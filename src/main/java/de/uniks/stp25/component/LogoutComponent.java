package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;
import java.awt.*;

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
    public LogoutComponent() {
    }

    @FXML
    public void initialize() {
        logoutButtonPopup.setOnMouseClicked(event -> handleLogout());
        returnButton.setOnMouseClicked(event -> returnToApp());
    }
    @FXML
    private void handleLogout() {
        boolean forget = forgetMeCheckBox.isSelected();
        if (app.isTest()) {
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
        if (mainRoot != null) {
            mainRoot.setEffect(null);
            mainRoot.setDisable(false);
        }
    }
}
