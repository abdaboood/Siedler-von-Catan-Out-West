package de.uniks.stp25.controller.subController;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.AuthController;
import de.uniks.stp25.controller.Controller;
import de.uniks.stp25.controller.MainController;
import de.uniks.stp25.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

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

    private Parent parent;
    private App app;

    @Override
    public String getTitle() {
        return "Out West - AuthScreen - Login";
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
            User user = new User().setName(username);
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
