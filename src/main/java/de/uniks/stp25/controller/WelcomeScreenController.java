package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.util.Constants;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;
import java.io.IOException;

@Controller
public class WelcomeScreenController{
    @FXML
    public Button pressAnyButton;
    @FXML
    public VBox container;

    private Parent parent;
    private App app;

    @Inject
    public WelcomeScreenController(App app ) {this.app = app;}

    @OnInit
    public void getTitle() {
         app.stage().setTitle("Out West - WelcomeScreen");
    }

    @OnRender
    public Parent render() {
        backgroundHandler();

        pressAnyButton.setOnAction(actionEvent -> {
            app.show("/authScreen");
        });
        pressAnyButton.setOnKeyPressed(keyEvent -> {
            app.show("/authScreen");
        });
        return parent;
    }

    private void backgroundHandler() {
        container.setBackground(new Background(new BackgroundImage(
                Constants.BACKGROUND_IMAGE,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, false)
        )));
    }
}
