package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import jakarta.websocket.OnClose;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.LOGIN_SUCCESSFUL;

@Component(view = "Login.fxml")
public class LoginComponent extends StackPane {
    public final CompositeDisposable subscriptions = new CompositeDisposable();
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
    public AuthService authService;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    App app;

    @Inject
    public LoginComponent() {
    }

    @OnRender
    public void render() {
        underlineHandler();

        returnButton.setOnAction(evt -> app.show("/authScreen"));

        EventHandler<ActionEvent> loginButtonHandler = event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            authService.login(username, password, rememberMeButton.isSelected(), "");
        };
        loginButton.setOnAction(loginButtonHandler);

        Disposable pwdSub = authService.getPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> {
            createLabel(result, passwordField);
        }));
        Disposable usernameSub = authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
            if (result.equals(LOGIN_SUCCESSFUL)) {
                app.show("/mainScreen");
            } else {
                createLabel(result, usernameField);
            }
        }));

        subscriptions.addAll(pwdSub, usernameSub);
    }


    private void underlineHandler() {
        EventHandler<MouseEvent> loginButtonMouseEnterHandler = mouseEvent -> loginButton.setUnderline(true);
        EventHandler<MouseEvent> loginButtonMouseExitHandler = mouseEvent -> loginButton.setUnderline(false);
        EventHandler<MouseEvent> returnButtonMouseEnterHandler = mouseEvent -> returnButton.setUnderline(true);
        EventHandler<MouseEvent> returnButtonMouseExitHandler = mouseEvent -> returnButton.setUnderline(false);

        loginButton.setOnMouseEntered(loginButtonMouseEnterHandler);
        loginButton.setOnMouseExited(loginButtonMouseExitHandler);
        returnButton.setOnMouseEntered(returnButtonMouseEnterHandler);
        returnButton.setOnMouseExited(returnButtonMouseExitHandler);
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
        subscriptions.clear();  // unsubscribe all reactive subscriptions

        if (returnButton != null) {
            returnButton.setOnAction(null);
            returnButton.setOnMouseExited(null);
            returnButton.setOnMouseEntered(null);
            returnButton = null;
        }
        if (loginButton != null) {
            loginButton.setOnAction(null);
            loginButton.setOnMouseEntered(null);
            loginButton.setOnMouseExited(null);
            loginButton = null;
        }
    }

    @OnClose
    public void onClose() {
        usernameField.clear();
        passwordField.clear();
        rememberMeButton.setSelected(false);
    }
}
