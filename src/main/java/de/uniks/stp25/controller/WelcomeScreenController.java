package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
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

//
//    @Override
//    public void init() {
//        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("view/WelcomeScreenView.fxml"));
//        fxmlLoader.setControllerFactory(c -> this);
//        try {
//            parent = fxmlLoader.load();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//
//    }

    public void destroy() {

    }

    public void setup() {

    }

    @OnInit
    public void getTitle() {
         app.stage().setTitle("Out West - WelcomeScreen");
    }

    @OnRender
    public Parent render() {
        pressAnyButton.setOnAction(actionEvent -> {
            app.show("/authScreen");
        });
        return parent;
    }
}
