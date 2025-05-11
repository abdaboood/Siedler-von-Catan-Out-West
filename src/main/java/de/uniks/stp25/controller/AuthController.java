package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.subController.OptionSubController;
import de.uniks.stp25.controller.subController.SignUpSubController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class AuthController implements Controller {
    @FXML
    public Button pressAnyButton;
    @FXML
    public VBox container;

    private Parent parent;
    private App app;

    public AuthController(App app) {
        this.app = app;
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("view/AuthScreenView.fxml"));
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
        return "Out West - WelcomeScreen";
    }

    @Override
    public Parent render() {
        pressAnyButton.setOnAction(actionEvent -> {
            container.getChildren().clear();
            OptionSubController optionSubController = new OptionSubController();
            optionSubController.init();
            Parent render = optionSubController.render();
            container.getChildren().add(render);
        });
        return parent;
    }
}
