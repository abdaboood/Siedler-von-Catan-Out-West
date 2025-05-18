package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.GameService;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Component(view = "Login.fxml")
public class LoginComponent extends VBox {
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
    GameService gameService;

    @Inject
    App app;

    @Inject
    public LoginComponent() {
    }

    public String getTitle() {
        return "";
    }

    @OnRender
    public void render() {
        returnButton.setOnAction(event -> app.show("/authScreen"));

        loginButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            authService.login(username, password, rememberMeButton.isSelected());
        });
        authService.getPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> {
            Label label = new Label(result);
            label.setTextFill(Color.RED);
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            pop.setTitle("Login Failed");
            pop.show(passwordField);
        }));

        authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
            if (result.equals("Login successfully")) {

                gameService.createGame("test12312321", "üasasdsad");
                gameService.getCreateGameErrorObserver().subscribe(result2 -> {
                    System.out.println(result2);
                });

                app.show("/mainScreen");
            } else {
                Label label = new Label(result);
                label.setTextFill(Color.RED);
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
                pop.setTitle("Login Failed");
                pop.show(usernameField);
            }
        }));
    }

    public void destroy() {

    }

}
