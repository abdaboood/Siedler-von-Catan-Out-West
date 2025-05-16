package de.uniks.stp25.controller.subController;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.AuthScreenController;
import de.uniks.stp25.controller.Controller;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.PopOver;

import java.io.IOException;
import java.util.Objects;

public class LoginSubController implements Controller {
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public Button loginButton;
    @FXML
    public Button returnButton;
    @FXML
    public VBox container;
    @FXML
    public CheckBox rememberMeButton;

    private TokenStorage tokenStorage = new TokenStorage();
    private final AuthService authService = new AuthService();
    private Parent parent;

    @Override
    public String getTitle() {
        return "Out West - AuthScreen - Login";
    }

    @Override
    public Parent render() {
       if(Objects.nonNull(tokenStorage.loadToken())){
           //-------------TODO------------//
           //leite an Main-Screen weiter wenn refresh-Token gespeichert ist
           //also ohne jegliche Überprüfungen oder weiterleitungen
           //-------------TODO------------//
       }

        returnButton.setOnAction(event -> {
            container.getChildren().clear();
            AuthScreenController authController = new AuthScreenController();
            authController.init();
            Parent render = authController.render();
            container.getChildren().add(render);
        });

        loginButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            authService.login(username, password,rememberMeButton.isSelected());

            authService.getPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> {
                Label label = new Label(result);
                label.setTextFill(Color.RED);
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                pop.setTitle("Login Failed");
                pop.show(passwordField);
            }));

            authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
                Label label = new Label(result);
                label.setTextFill(Color.RED);
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
                pop.setTitle("Login Failed");
                pop.show(usernameField);
            }));
            //app.show(new MainController());
        });
        return parent;
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("subView/LoginSub.fxml"));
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
