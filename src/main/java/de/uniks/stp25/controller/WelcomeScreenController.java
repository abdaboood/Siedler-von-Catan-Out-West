package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.util.Constants;
import jakarta.websocket.OnClose;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Controller
public class WelcomeScreenController{
    @FXML
    public Button pressAnyButton;
    @FXML
    public VBox container;
    @FXML
    public StackPane root;
    @FXML
    public ImageView background;

    @Inject
    public App app;

    public PauseTransition delay;


    @Inject
    public WelcomeScreenController(  ) {}

    @OnInit
    public void getTitle() {
        app.stage().setTitle("Out West - WelcomeScreen");
    }

    @OnRender
    public void render() {
        background.setImage(Constants.BACKGROUND_IMAGE);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());
        background.setPreserveRatio(false);

        pressAnyButton.setVisible(false);
        container.setVisible(false);

        delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(event -> {
            fadeInNode(container);
            pressAnyButton.setVisible(true);
        });
        delay.play();

        pressAnyButton.setOnAction(actionEvent -> app.show("/authScreen"));
        pressAnyButton.setOnKeyPressed(keyEvent -> app.show("/authScreen"));
    }

    private void fadeInNode(Node node) {
        node.setOpacity(0);
        node.setVisible(true);
        FadeTransition fade = new FadeTransition(Duration.millis(1000), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    @OnDestroy
    public void destroy() {
        // Stop and clear the transition
        if (delay != null) {
            delay.stop();
            delay.setOnFinished(null);
        }

        // Remove listeners
        pressAnyButton.setOnAction(null);
        pressAnyButton.setOnKeyPressed(null);
    }

    @OnClose
    public void onClose() {
        if (delay != null) {
            delay.stop();
            delay.setOnFinished(null);
        }

        pressAnyButton.setVisible(false);
        container.setVisible(false);
    }

}
