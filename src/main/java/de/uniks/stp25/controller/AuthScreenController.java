package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.component.LoginComponent;
import de.uniks.stp25.component.SignUpComponent;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Controller
public class AuthScreenController {
    @FXML
    public Button loginButton;
    @FXML
    public Button signUpButton;
    @FXML
    public VBox container;
    @FXML
    private StackPane root;
    @FXML
    private ImageView background;

    @SubComponent
    @Inject
    LoginComponent loginComponent;

    @SubComponent
    @Inject
    SignUpComponent signUpComponent;

    private final App app;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    AuthService authService;

    @Inject
    public AuthScreenController(App app) {
        this.app = app;
    }


    @OnInit
    public void getTitle() {
        app.stage().setTitle("Out West - AuthScreen");
    }

    @OnRender
    public void render() {
        background.setImage(Constants.BACKGROUND_IMAGE);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());
        background.setPreserveRatio(false);

        signUpButton.setOnMouseEntered(event -> signUpButton.setUnderline(true));
        signUpButton.setOnMouseExited(event -> signUpButton.setUnderline(false));

        loginButton.setOnMouseEntered(event -> loginButton.setUnderline(true));
        loginButton.setOnMouseExited(event -> loginButton.setUnderline(false));

        signUpButton.setOnAction(event -> {
            container.getChildren().clear();
            signUpComponent.container = this.container;
            container.getChildren().add(signUpComponent);
        });

        //if a refreshToken exists then change directly to the mainScreen
        authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
            if (result.equals("Login successfully")) {
                app.show("/mainScreen");
            }
        }));

        loginButton.setOnAction(event -> {
            //check for refreshToken
            if(tokenStorage.loadRefreshToken() != null) {
                authService.login("","", false);
            }else {
                container.getChildren().clear();
                loginComponent.container = this.container;
                container.getChildren().add(loginComponent);
            }
        });
    }

    private void backgroundHandler() {
        container.setBackground(new Background(new BackgroundImage(
                Constants.BACKGROUND_IMAGE,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, false)
        )));
    }
}
