package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.Notifications;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.LOGIN_SUCCESSFUL;

@Component(view = "Login.fxml")
public class LoginComponent extends StackPane {
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public Button loginButton;
    @FXML
    public Button returnButton;
    @FXML
    public VBox container;
    @FXML
    public CheckBox rememberMeButton;

    @Inject
    TokenStorage tokenStorage;
    @Inject
    AuthService authService;

    @Inject
    App app;

    @Inject
    public LoginComponent() {
    }

    @OnRender
    public void render() {
        underlineHandler();

        returnButton.setOnAction(event -> app.show("/authScreen"));

        loginButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            authService.login(username, password, rememberMeButton.isSelected(), "");
        });
        authService.getPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> {
            Label label = new Label(result);
            label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
            label.getStyleClass().add("errorMessage");
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            pop.setTitle("Login Failed");
            pop.show(passwordField);
        }));

        authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
            if (result.equals(LOGIN_SUCCESSFUL)) {
                Notifications.create()
                        .title("Login Successful")
                        .text(usernameField.getText() + " Welcome to OUT WEST")
                        .showConfirm();
                app.show("/mainScreen");
            } else {
                Label label = new Label(result);
                label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                label.getStyleClass().add("errorMessage");                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
                pop.setTitle("Login Failed");
                pop.show(usernameField);
            }
        }));
    }

    private void underlineHandler() {
        loginButton.setOnMouseEntered(mouseEvent -> loginButton.setUnderline(true));
        loginButton.setOnMouseExited(mouseEvent -> loginButton.setUnderline(false));
        returnButton.setOnMouseEntered(mouseEvent -> returnButton.setUnderline(true));
        returnButton.setOnMouseExited(mouseEvent -> returnButton.setUnderline(false));
    }

    public void destroy() {
    }

}
