package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.ResourceService;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import jakarta.websocket.OnClose;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.LOGIN_SUCCESSFUL;

@Component(view = "SignUp.fxml")
public class SignUpComponent extends StackPane {
    public final CompositeDisposable subscriptions = new CompositeDisposable();
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public PasswordField repeatPasswordField;
    @FXML
    public Button signUpButton;
    @FXML
    public VBox container;
    @FXML
    public Button returnButton;
    @FXML
    public Label leftLabel;
    @FXML
    public ImageView avatarImageView;
    @FXML
    public Label rightLabel;
    @Inject
    public AuthService authService;
    @Inject
    App app;
    private String avatar;
    private int count = 0;

    @Inject
    public SignUpComponent() {
    }


    @OnRender
    public void render() {
        underlineHandler();

        returnButton.setOnAction(evt -> app.show("/authScreen"));

        EventHandler<ActionEvent> signUpButtonHandler = event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String repeatPassword = repeatPasswordField.getText();
            authService.signUp(username, password, repeatPassword, avatar);
        };
        signUpButton.setOnAction(signUpButtonHandler);

        Disposable pwdSub = authService.getPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> createLabel(result, passwordField)));

        Disposable usernameSub = authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
            if (result.equals(LOGIN_SUCCESSFUL)) {
                app.show("/mainScreen");
            } else {
                createLabel(result, usernameField);
            }
        })
        );

        Disposable repeatPwdSub = authService.getRepeatPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> createLabel(result, repeatPasswordField)));

        subscriptions.addAll(pwdSub, usernameSub, repeatPwdSub);

    }

    private void createLabel(String result, TextField textField) {
        Label label = new Label(result);
        label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        label.getStyleClass().add("errorMessage");
        PopOver pop = new PopOver(label);
        pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
        pop.setTitle("Sign Up Failed");
        safeShowPopOver(pop, textField);
    }

    @OnRender
    public void setAvatarImageView() {
        EventHandler<MouseEvent> leftLabelClickHandler = event -> {
            if (count > 1) count--;
            else count = 5;
            avatarImageView.setImage(ResourceService.loadPlayerAvatar(String.valueOf(count)));
            avatar = ResourceService.loadPlayerAvatar(String.valueOf(count)).getUrl();
        };
        leftLabel.setOnMouseClicked(leftLabelClickHandler);

        EventHandler<MouseEvent> rightLabelClickHandler = event -> {
            if (count < 5) count++;
            else count = 1;
            avatarImageView.setImage(ResourceService.loadPlayerAvatar(String.valueOf(count)));
            avatar = ResourceService.loadPlayerAvatar(String.valueOf(count)).getUrl();
        };
        rightLabel.setOnMouseClicked(rightLabelClickHandler);
    }

    private void underlineHandler() {
        signUpButton.setOnMouseEntered(mouseEvent -> signUpButton.setUnderline(true));
        signUpButton.setOnMouseExited(mouseEvent -> signUpButton.setUnderline(false));
        returnButton.setOnMouseEntered(mouseEvent -> returnButton.setUnderline(true));
        returnButton.setOnMouseExited(mouseEvent -> returnButton.setUnderline(false));
        leftLabel.setOnMouseEntered(mouseEvent -> leftLabel.setUnderline(true));
        leftLabel.setOnMouseExited(mouseEvent -> leftLabel.setUnderline(false));
        rightLabel.setOnMouseEntered(mouseEvent -> rightLabel.setUnderline(true));
        rightLabel.setOnMouseExited(mouseEvent -> rightLabel.setUnderline(false));
    }

    public void safeShowPopOver(PopOver pop, TextField field) {
        Platform.runLater(() -> {
            if (field.getScene() != null && field.localToScreen(field.getBoundsInLocal()) != null) {
                pop.show(field);
            } else {
                // Noch etwas später versuchen
                Platform.runLater(() -> {
                    if (field.getScene() != null && field.localToScreen(field.getBoundsInLocal()) != null) {
                        pop.show(field);
                    }
                });
            }
        });
    }

    @OnDestroy
    public void destroy() {
        subscriptions.clear();  // dispose reactive subscriptions

        // Remove event handlers explicitly
        if( returnButton != null) {
            returnButton.setOnAction(null);
            returnButton.setOnMouseExited(null);
            returnButton.setOnMouseEntered(null);
            returnButton = null;
        }
        if (signUpButton != null) {
            signUpButton.setOnMouseEntered(null);
            signUpButton.setOnMouseExited(null);
            signUpButton = null;
        }
        if (avatarImageView != null) {
            avatarImageView.setOnMouseClicked(null);
            avatarImageView.setOnMouseEntered(null);
            avatarImageView.setOnMouseExited(null);
            avatarImageView = null;
        }

        if (leftLabel != null) {
            leftLabel.setOnMouseClicked(null);
            leftLabel.setOnMouseEntered(null);
            leftLabel.setOnMouseExited(null);
            leftLabel = null;
        }
        if (rightLabel != null) {
            rightLabel.setOnMouseClicked(null);
            rightLabel.setOnMouseEntered(null);
            rightLabel.setOnMouseExited(null);
            rightLabel = null;
        }
        }

    @OnClose
    public void onClose() {
        usernameField.clear();
        passwordField.clear();
        repeatPasswordField.clear();

        count = 1;
        avatarImageView.setImage(ResourceService.loadPlayerAvatar(String.valueOf(count)));
        avatar = ResourceService.loadPlayerAvatar(String.valueOf(count)).getUrl();
    }

}
