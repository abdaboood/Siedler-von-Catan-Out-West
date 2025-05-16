package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import javax.inject.Inject;
import java.util.Objects;

@Component(view = "Login.fxml")
public class LoginComponent extends VBox {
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

    @Inject
    TokenStorage tokenStorage;
    @Inject
    AuthService authService;

    private Parent parent;
    private App app;

    @Inject
    public LoginComponent() {
    }

    public String getTitle() {
        return "";
    }

    public Parent render() {
        if (Objects.nonNull(tokenStorage.loadToken())) {
            authService.login(null, null, false);
        }

        returnButton.setOnAction(event -> {
            app.show("/authScreen");
        });

        loginButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            authService.login(username, password, rememberMeButton.isSelected());

            authService.getPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> {
                Label label = new Label(result);
                label.setTextFill(Color.RED);
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                pop.setTitle("Login Failed");
                pop.show(passwordField);
            }));

            authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
                if (result.equals("Login successfully")) {
                    app.show("/mainScreen");
                }
                Label label = new Label(result);
                label.setTextFill(Color.RED);
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
                pop.setTitle("Login Failed");
                pop.show(usernameField);
            }));

        });
        return parent;
    }

//    public void init() {
//        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("subView/LoginSub.fxml"));
//        fxmlLoader.setControllerFactory(c -> this);
//        try {
//            parent = fxmlLoader.load();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }

    public void destroy() {

    }

    public void setup() {

    }
}
