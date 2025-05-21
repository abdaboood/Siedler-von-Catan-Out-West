package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;
import java.util.Stack;

@Component(view = "Login.fxml")
public class LoginComponent extends StackPane {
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
    @FXML
    private StackPane root;
    @FXML
    private ImageView background;

    @Inject
    TokenStorage tokenStorage;
    @Inject
    AuthService authService;

    @Inject
    App app;

    @Inject
    public LoginComponent() {
    }

    public String getTitle() {
        return "";
    }

    @OnRender
    public void render() {
        background.setImage(Constants.BACKGROUND_IMAGE);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());
        background.setPreserveRatio(false);

        underlineHandler();

        returnButton.setOnAction(event -> app.show("/authScreen"));

        loginButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            authService.login(username, password, rememberMeButton.isSelected());
        });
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
            } else {
                Label label = new Label(result);
                label.setTextFill(Color.RED);
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
                pop.setTitle("Login Failed");
                pop.show(usernameField);
            }
        }));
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

    private void underlineHandler() {
        loginButton.setOnMouseEntered(mouseEvent -> loginButton.setUnderline(true));
        loginButton.setOnMouseExited(mouseEvent -> loginButton.setUnderline(false));
        returnButton.setOnMouseEntered(mouseEvent -> returnButton.setUnderline(true));
        returnButton.setOnMouseExited(mouseEvent -> returnButton.setUnderline(false));
    }

    public void destroy() {

    }

}
