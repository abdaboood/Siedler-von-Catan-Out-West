package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.ResourceService;
import de.uniks.stp25.util.Constants;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Component(view = "SignUp.fxml")
public class SignUpComponent extends StackPane {
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public PasswordField repeatPasswordField;
    @FXML
    public Button signUpButton;
    @FXML
    public VBox container;
    @FXML
    public Button returnButton;
    @FXML
    public Label leftLabel;
    @FXML
    public ImageView avatarImageView;
    @FXML
    public Label rightLabel;
    @FXML
    private StackPane root;
    @FXML
    private ImageView background;

    @Inject
    AuthService authService;
    @Inject
    App app;

    private int count = 0;

    @Inject
    public SignUpComponent() {
    }


    public void destroy() {
    }


    public String getTitle() {

        return "";
    }

    @OnRender
    public void setAvatarImageView() {
        leftLabel.setOnMouseClicked(event -> {
            if (count > 1) {
                count = count - 1;
            }else {
                count = 5;
            }
            avatarImageView.setImage(ResourceService.loadPlayerAvatar(String.valueOf(count)));
        });
        rightLabel.setOnMouseClicked(event -> {
            if (count < 5) {
                count = count + 1;
            }else {
                count = 1;
            }
            avatarImageView.setImage(ResourceService.loadPlayerAvatar(String.valueOf(count)));
        });
    }

    @OnRender
    public void render() {
        background.setImage(Constants.BACKGROUND_IMAGE);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());
        background.setPreserveRatio(false);

        underlineHandler();

        returnButton.setOnAction(event -> app.show("/authScreen"));

        signUpButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String repeatPassword = repeatPasswordField.getText();
            authService.signUp(username, password, repeatPassword);

        });

        authService.getPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> {
            Label label = new Label(result);
            label.setTextFill(Color.RED);
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            pop.setTitle("Sign Up Failed");
            pop.show(passwordField);
        }));

        authService.getUsernameObserver().subscribe(result -> Platform.runLater(() -> {
            if (result.equals("Sign-Up successfully")) {
                app.show("/mainScreen",count);
            } else {
                Label label = new Label(result);
                label.setTextFill(Color.RED);
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
                pop.setTitle("Sign Up Failed");
                pop.show(usernameField);
            }
        }));

        authService.getRepeatPasswordErrorObserver().subscribe(result -> Platform.runLater(() -> {
            Label label = new Label(result);
            label.setTextFill(Color.RED);
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
            pop.setTitle("Sign Up Failed");
            pop.show(repeatPasswordField);
        }));
    }


    private void underlineHandler() {
        signUpButton.setOnMouseEntered(mouseEvent -> signUpButton.setUnderline(true));
        signUpButton.setOnMouseExited(mouseEvent -> signUpButton.setUnderline(false));
        returnButton.setOnMouseEntered(mouseEvent -> returnButton.setUnderline(true));
        returnButton.setOnMouseExited(mouseEvent -> returnButton.setUnderline(false));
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
