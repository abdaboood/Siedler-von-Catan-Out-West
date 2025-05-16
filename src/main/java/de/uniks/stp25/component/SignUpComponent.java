package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;
import java.io.IOException;

@Component(view = "SignUp.fxml")
public class SignUpComponent extends VBox {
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

    @Inject
    AuthService authService;
    private Parent parent;
    @Inject
    App app;

    @Inject
    public SignUpComponent() {}


    public void destroy() {
    }

    public void setup() {
    }

    public String getTitle() {
        return "";
    }

    @OnRender
    public void render() {
        returnButton.setOnAction(event -> {
            app.show("/authScreen");
        });

        signUpButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String repeatPassword = repeatPasswordField.getText();
            authService.signUp(username, password, repeatPassword);

            authService.getPasswordErrorObserver().subscribe(result -> {
                Platform.runLater(() -> {
                    Label label = new Label(result);
                    label.setTextFill(Color.RED);
                    PopOver pop = new PopOver(label);
                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    pop.setTitle("Sign Up Failed");
                    pop.show(passwordField);
                });
            });

            authService.getUsernameObserver().subscribe(result -> {
                Platform.runLater(() -> {
                    if (result.equals("Sign-Up successfully")){
                        app.show("/mainScreen");
                    }else {
                        Label label = new Label(result);
                        label.setTextFill(Color.RED);
                        PopOver pop = new PopOver(label);
                        pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
                        pop.setTitle("Sign Up Failed");
                        pop.show(usernameField);
                    }
                });
            });

            authService.getRepeatPasswordErrorObserver().subscribe(result -> {
                Platform.runLater(() -> {
                    Label label = new Label(result);
                    label.setTextFill(Color.RED);
                    PopOver pop = new PopOver(label);
                    pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
                    pop.setTitle("Sign Up Failed");
                    pop.show(repeatPasswordField);
                });
            });
        });
    }
}
