package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.subController.LoginSubController;
import de.uniks.stp25.controller.subController.SignUpSubController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;
import java.io.IOException;

@Controller
public class AuthScreenController{
    @FXML
    public Button loginButton;
    @FXML
    public Button signUpButton;
    @FXML
    public VBox container;

    private Parent parent;
    private App app;

    @Inject
    public AuthScreenController(App app){this.app = app;}


    @OnInit
    public void getTitle() {
        app.stage().setTitle("Out West - AuthScreen");
    }

    @OnRender
    public Parent render(){
        signUpButton.setOnAction(event -> {
            container.getChildren().clear();
            SignUpSubController signUpSubController = new SignUpSubController(app);
            signUpSubController.init();
            Parent render = signUpSubController.render();
            container.getChildren().add(render);
        });

        loginButton.setOnAction(event -> {
            container.getChildren().clear();
            LoginSubController loginSubController = new LoginSubController(app);
            loginSubController.init();
            Parent render = loginSubController.render();
            container.getChildren().add(render);
        });
        return parent;
    }

    @OnInit
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("controller/AuthScreen.fxml"));
        fxmlLoader.setControllerFactory(c -> this);
        try {
            parent = fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void destroy() {

    }

    public void setup() {

    }
}
