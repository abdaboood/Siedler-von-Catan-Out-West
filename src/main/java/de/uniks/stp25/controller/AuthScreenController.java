package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.component.LoginComponent;
import de.uniks.stp25.component.SignUpComponent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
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

    @SubComponent
    @Inject
    LoginComponent loginComponent;

    @SubComponent
    @Inject
    SignUpComponent signUpComponent;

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
    public void render() {
        signUpButton.setOnAction(event -> {
            container.getChildren().clear();
            signUpComponent.container = this.container;
            container.getChildren().add(signUpComponent);
        });

        loginButton.setOnAction(event -> {
            container.getChildren().clear();
            loginComponent.container = this.container;
            container.getChildren().add(loginComponent);
        });
    }
}
