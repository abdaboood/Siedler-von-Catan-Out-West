package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.service.TokenStorage;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;

@Component(view="Logout.fxml")
public class LogoutComponent extends StackPane {
    @FXML
    Button logoutButton;

    @FXML
    Button returnButton;

    @FXML
    CheckBox forgetMeCheckBox;

    @Inject
    TokenStorage tokenStorage;
    @Inject
    App app;
    @Inject
    PioneersApiService pioneersApiService;

    public StackPane parentPane;
    public VBox contentBox;
    public Region mainRoot;


    @Inject
    public LogoutComponent(){}

    @FXML
    public void initialize() {
        logoutButton.setOnAction(event -> handleLogout());
        returnButton.setOnAction(event -> returnToApp());
    }

    @FXML
    private void handleLogout() {
        String userId = tokenStorage.getUserId();

        if (userId != null) {
            pioneersApiService.patchUser(userId, null, "offline", null, null)
                    .subscribe(response -> {
                        if (!response.isSuccessful()) {
                            System.out.println("Logout auf Server fehlgeschlagen: " + response.code());
                        }
                    }, throwable -> {
                        System.out.println("Fehler beim Logout: " + throwable.getMessage());
                    });
        }

        // Sitzung lokal beenden
        tokenStorage.setAccessToken(null);
        tokenStorage.setUserId(null);

        // ForgetMe
        if (forgetMeCheckBox.isSelected()) {
            tokenStorage.removeRefreshToken();
        }

        app.show("/welcomeScreen");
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
