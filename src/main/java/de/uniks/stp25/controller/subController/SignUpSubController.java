package de.uniks.stp25.controller.subController;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.Controller;
import de.uniks.stp25.service.AuthService;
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

import java.io.IOException;

public class SignUpSubController implements Controller {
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

    AuthService authService = new AuthService();
    private Parent parent;
    private App app;

    public SignUpSubController(App app) {
        this.app = app;
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("subView/SignUpSub.fxml"));
        fxmlLoader.setControllerFactory(c -> this);
        try {
            parent = fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void destroy() {

    }

    @Override
    public void setup() {

    }

    @Override
    public String getTitle() {
        return "Out West - AuthScreen - Sign Up";
    }

    @Override
    public Parent render() {
        returnButton.setOnAction(event -> {
            app.show("/authScreen");
        });

        signUpButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String repeatPassword = repeatPasswordField.getText();
            authService.signUp(username, password, repeatPassword);

            //TODO Amir Fehlermeldungen nur bei Fehler anzeigen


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
                    if (result.equals("Sign-Up successfully")) {
                        app.show("/mainScreen");
                    }
                    Label label = new Label(result);
                    label.setTextFill(Color.RED);
                    PopOver pop = new PopOver(label);
                    pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
                    pop.setTitle("Sign Up Failed");
                    pop.show(usernameField);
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
        return parent;
    }
}
