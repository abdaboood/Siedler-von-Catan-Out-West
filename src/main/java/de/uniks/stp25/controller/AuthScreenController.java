package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.component.LoginComponent;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.component.SignUpComponent;
import de.uniks.stp25.component.SoundEffectMuteComponent;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.MediaProvider;
import io.reactivex.rxjava3.disposables.Disposable;
import jakarta.websocket.OnClose;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

import static de.uniks.stp25.service.sound.enums.SoundEffect.LOGIN_SIGNUP;

@Controller
public class AuthScreenController {
    private final App app;
    @FXML
    public Button loginButton;
    @FXML
    public Button signUpButton;
    @FXML
    public VBox container;
    @FXML
    public MediaView vid;
    @FXML
    public StackPane root;
    @FXML
    public ImageView background;
    @SubComponent
    @Inject
    public LoginComponent loginComponent;
    @SubComponent
    @Inject
    public SignUpComponent signUpComponent;
    @FXML
    public HBox musicContainer;
    @SubComponent
    @Inject
    public MusicSettingComponent musicSettingComponent;
    @FXML
    public HBox soundEffectContainer;
    @SubComponent
    @Inject
    SoundEffectMuteComponent soundEffectMuteComponent;

    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public AuthService authService;
    @Inject
    public MediaProvider mediaProvider;
    public Disposable usernameObserverSubscription;

    @Inject
    SoundService soundService;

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

        MediaPlayer player = Constants.getBackgroundVideo();
        if (player != null) {
            vid.setMediaPlayer(player);
            vid.fitWidthProperty().bind(root.widthProperty());
            vid.fitHeightProperty().bind(root.heightProperty());
            vid.setPreserveRatio(false);
        }

        //add MusicSetting
        musicContainer.getChildren().add(musicSettingComponent);
        if (soundEffectMuteComponent != null) {
            soundEffectContainer.getChildren().add(soundEffectMuteComponent);
        }
        setUnderline();

        signUpButton.setOnAction(event -> {
            container.getChildren().clear();
            signUpComponent.container = this.container;
            signUpComponent.root = this.root;
            container.getChildren().add(signUpComponent);
        });

        //if a refreshToken exists, then change directly to the mainScreen
        usernameObserverSubscription = authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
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
                        .owner(app.stage())
                        .show();
                if (soundService != null) {
                    try {
                        soundService.play(LOGIN_SIGNUP);
                    } catch (Exception e) {
                        System.err.println("Fehler beim Abspielen des Sounds: " + e);
                    }
                }

                app.show("/mainScreen");
            }
        }));

        loginButton.setOnAction(event -> {
            //check for refreshToken
            if (tokenStorage.loadRefreshToken() != null) {
                authService.login("", "", false, "");
            } else {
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

    @OnDestroy
    public void destroy() {
        if (loginComponent != null) {
            loginComponent.destroy();
        }
        if (signUpComponent != null) {
            signUpComponent.destroy();
        }
        if (musicSettingComponent != null) {
            musicSettingComponent.destroy();
        }

        container.getChildren().remove(loginComponent);
        container.getChildren().remove(signUpComponent);
        musicContainer.getChildren().clear();

        if (usernameObserverSubscription != null && !usernameObserverSubscription.isDisposed()) {
            usernameObserverSubscription.dispose();
        }

        if (loginButton != null) {
            loginButton.setOnAction(null);
            loginButton.setOnMouseEntered(null);
            loginButton.setOnMouseExited(null);
        }

        if (signUpButton != null) {
            signUpButton.setOnAction(null);
            signUpButton.setOnMouseEntered(null);
            signUpButton.setOnMouseExited(null);
        }
    }

    @OnClose
    public void onClose() {
        if (loginComponent != null && loginComponent.usernameField != null) {
            loginComponent.usernameField.clear();
            loginComponent.passwordField.clear();
        }

        if (signUpComponent != null && signUpComponent.usernameField != null) {
            signUpComponent.usernameField.clear();
            signUpComponent.passwordField.clear();
        }

        tokenStorage = null;
    }
}
