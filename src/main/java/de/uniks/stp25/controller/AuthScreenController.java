package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.component.LoginSubController;
import de.uniks.stp25.component.SignUpSubController;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Controller
public class AuthScreenController {
    @FXML
    public Button loginButton;
    @FXML
    public Button signUpButton;
    @FXML
    public VBox container;

    private Parent parent;
    private final App app;

    @Inject
    public AuthScreenController(App app) {
        this.app = app;
    }


    @OnInit
    public void getTitle() {
        app.stage().setTitle("Out West - AuthScreen");
    }

    @OnRender
    public Parent render() {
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
}
