package de.uniks.stp25.controller.subController;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.Controller;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class OptionSubController implements Controller {
    @FXML
    public Button loginButton;
    @FXML
    public Button signUpButton;
    @FXML
    public VBox container;

    private Parent parent;

    @Override
    public String getTitle() {
        return "Out West - AuthScreen - Option";
    }

    @Override
    public Parent render(){
        signUpButton.setOnAction(event -> {
            container.getChildren().clear();
            SignUpSubController signUpSubController = new SignUpSubController();
            signUpSubController.init();
            Parent render = signUpSubController.render();
            container.getChildren().add(render);
        });

        loginButton.setOnAction(event -> {
            container.getChildren().clear();
            LoginSubController loginSubController = new LoginSubController();
            loginSubController.init();
            Parent render = loginSubController.render();
            container.getChildren().add(render);
        });
        return parent;
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("subView/OptionSubView.fxml"));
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
