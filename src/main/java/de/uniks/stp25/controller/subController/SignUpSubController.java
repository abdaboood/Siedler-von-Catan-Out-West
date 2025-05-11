package de.uniks.stp25.controller.subController;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.AuthController;
import de.uniks.stp25.controller.Controller;
import de.uniks.stp25.service.AuthService;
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
    public CheckBox rememberMeCheckBox;
    @FXML
    public Button signUpButton;
    @FXML
    public ToggleButton signInToggleButton;
    @FXML
    public VBox container;

    private Parent parent;
    private App app;

    public SignUpSubController(App app) {
        this.app = app;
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
        return "";
    }

    @Override
    public Parent render() {
        signInToggleButton.setOnAction(event -> {
            container.getChildren().clear();
            AuthController authController = new AuthController(app);
            authController.init();
            Parent render = authController.render();
            container.getChildren().add(render);
        });
        return parent;
    }
}
