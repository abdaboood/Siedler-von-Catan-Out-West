package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.component.LoginComponent;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.component.SignUpComponent;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.MediaView;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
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
    public MediaView vid;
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
    @FXML
    private HBox musicContainer;

    @SubComponent
    @Inject
    MusicSettingComponent musicSettingComponent;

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
//        background.setImage(Constants.BACKGROUND_IMAGE);
//        background.fitWidthProperty().bind(root.widthProperty());
//        background.fitHeightProperty().bind(root.heightProperty());
//        background.setPreserveRatio(false);

        vid.setMediaPlayer(Constants.BACKGROUND_VIDEO);
        vid.fitWidthProperty().bind(root.widthProperty());
        vid.fitHeightProperty().bind(root.heightProperty());
        vid.setPreserveRatio(false);

        //add MusicSetting
        musicContainer.getChildren().add(musicSettingComponent);


        setUnderline();

        signUpButton.setOnAction(event -> {
            container.getChildren().clear();
            signUpComponent.container = this.container;
            container.getChildren().add(signUpComponent);
        });

        //if a refreshToken exists then change directly to the mainScreen
        authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
            if (result.equals("Login successfully")) {
                ImageView avatar;
                if (tokenStorage.getAvatar() != null) {
                    avatar = new ImageView(new Image(tokenStorage.getAvatar()));
                } else {
                    avatar = new ImageView(new Image(Constants.QUESTION_PATH));
                }
                avatar.setFitHeight(70);
                avatar.setFitWidth(70);
                Notifications.create()
                        .darkStyle()
                        .title("Yeehaw, Partner!")
                        .text("Welcome to Out West")
                        .hideAfter(Duration.seconds(4))
                        .graphic(avatar)
                        .show();
                app.show("/mainScreen");
            }
        }));

        loginButton.setOnAction(event -> {
            //check for refreshToken
            if(tokenStorage.loadRefreshToken() != null) {
                authService.login("","", false, "");
            }else {
                container.getChildren().clear();
                loginComponent.container = this.container;
                container.getChildren().add(loginComponent);
            }
        });
    }

    private void setUnderline() {
        signUpButton.setOnMouseEntered(event -> signUpButton.setUnderline(true));
        signUpButton.setOnMouseExited(event -> signUpButton.setUnderline(false));

        loginButton.setOnMouseEntered(event -> loginButton.setUnderline(true));
        loginButton.setOnMouseExited(event -> loginButton.setUnderline(false));
    }

}
