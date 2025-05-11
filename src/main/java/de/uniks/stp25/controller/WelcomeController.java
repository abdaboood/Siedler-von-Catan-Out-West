package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class WelcomeController implements Controller {
    @FXML
    public Button pressAnyButton;
    @FXML
    public VBox container;

    private Parent parent;
    private App app;

    public WelcomeController(App app) {
        this.app = app;
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("view/WelcomeScreenView.fxml"));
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
            app.showAuthScreen();
        });
        return parent;
    }
}
