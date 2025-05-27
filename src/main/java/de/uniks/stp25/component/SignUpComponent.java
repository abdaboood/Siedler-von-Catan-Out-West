package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.ResourceService;
import de.uniks.stp25.util.Constants;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.Notifications;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.LOGIN_SUCCESSFUL;

@Component(view = "SignUp.fxml")
public class SignUpComponent extends StackPane {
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
    AuthService authService;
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

        returnButton.setOnAction(event -> app.show("/authScreen"));

        signUpButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String repeatPassword = repeatPasswordField.getText();
            authService.signUp(username, password, repeatPassword, avatar);

        });

        authService.getPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> {
            Label label = new Label(result);
            label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
            label.getStyleClass().add("errorMessage");
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            pop.setTitle("Sign Up Failed");
            pop.setId("passwordError");
           safeShowPopOver(pop, passwordField);
        }));

        authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
            if (result.equals(LOGIN_SUCCESSFUL)) {
                app.show("/mainScreen");
            } else {
                Label label = new Label(result);
                label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                label.getStyleClass().add("errorMessage");                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
                pop.setTitle("Sign Up Failed");
                pop.setId("usernameError");
                safeShowPopOver(pop, usernameField);
            }}));

        authService.getRepeatPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> {
            Label label = new Label(result);
            label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
            label.getStyleClass().add("errorMessage");
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
            pop.setTitle("Sign Up Failed");
            pop.setId("repeatPasswordError");
            safeShowPopOver(pop, repeatPasswordField);
        }));
    }

    @OnRender
    public void setAvatarImageView() {
        leftLabel.setOnMouseClicked(event -> {
            if (count > 1) {
                count = count - 1;
            }else {
                count = 5;
            }
            avatarImageView.setImage(ResourceService.loadPlayerAvatar(String.valueOf(count)));
            avatar = ResourceService.loadPlayerAvatar(String.valueOf(count)).getUrl();
        });
        rightLabel.setOnMouseClicked(event -> {
            if (count < 5) {
                count = count + 1;
            }else {
                count = 1;
            }
            avatarImageView.setImage(ResourceService.loadPlayerAvatar(String.valueOf(count)));
            avatar = ResourceService.loadPlayerAvatar(String.valueOf(count)).getUrl();
        });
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

}
