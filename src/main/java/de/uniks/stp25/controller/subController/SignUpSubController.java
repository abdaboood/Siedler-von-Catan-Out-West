package de.uniks.stp25.controller.subController;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.AuthController;
import de.uniks.stp25.controller.Controller;
import de.uniks.stp25.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;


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

    private Parent parent;
    private App app;

    public SignUpSubController() {
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("subView/SignUpSubView.fxml"));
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
            container.getChildren().clear();
            AuthController authController = new AuthController();
            authController.init();
            Parent render = authController.render();
            container.getChildren().add(render);
        });

        signUpButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String repeatPassword = repeatPasswordField.getText();
            User user = new User()
                    .setName(username);
            //app.show(new MainController());
        });
        return parent;
    }
}
