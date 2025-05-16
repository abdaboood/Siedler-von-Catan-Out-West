package de.uniks.stp25.controller.subController;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.AuthController;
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
import org.controlsfx.control.*;

import javax.inject.Inject;
import java.io.IOException;

public class LoginSubController implements Controller {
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

    private final AuthService authService;
    private Parent parent;
    @Override
    public String getTitle() {
        return "Out West - AuthScreen - Login";
    }

    @Inject
    public LoginSubController(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public Parent render() {
        returnButton.setOnAction(event -> {
            container.getChildren().clear();
            AuthController authController = new AuthController();
            authController.init();
            Parent render = authController.render();
            container.getChildren().add(render);
        });

        loginButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            authService.login(username, password);
            authService.getPublishSubject().subscribe(result -> Platform.runLater(() -> {
                Label label = new Label(result);
                label.setTextFill(Color.RED);
                if (usernameField.getText().isEmpty()) {
                    PopOver pop = new PopOver(label);
                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    pop.setTitle("Login Failed");
                    pop.show(usernameField);
                } else if (passwordField.getText().isEmpty()) {
                    PopOver pop = new PopOver(label);
                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    pop.setTitle("Login Failed");
                    pop.show(passwordField);
                } else {
                    PopOver pop = new PopOver(label);
                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    pop.setTitle("Login Failed");
                    pop.show(passwordField);
                }
            }));
            //app.show(new MainController());
        });
        return parent;
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("subView/LoginSubView.fxml"));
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
}
