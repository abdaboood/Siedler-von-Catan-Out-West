package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.util.Constants;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Controller
public class WelcomeScreenController {
    @FXML
    public Button pressAnyButton;
    @FXML
    public VBox container;
    @FXML
    private StackPane root;
    @FXML
    private ImageView background;
    @FXML
    private HBox musicContainer;

    private final App app;

    @SubComponent
    @Inject
    MusicSettingComponent musicSettingComponent;

    @Inject
    public WelcomeScreenController(App app ) {this.app = app;}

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

        //add MusicSetting
        musicContainer.getChildren().add(musicSettingComponent);

        // Verstecke die UI-Elemente initial
        pressAnyButton.setVisible(false);
        container.setVisible(false); // container enthält Label und Button

        // Nach 3 Sekunden langsam einblenden
        PauseTransition delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(event -> {
            fadeInNode(container, 1000); // 1 Sekunde Einblendung
            pressAnyButton.setVisible(true); // optional, da im container enthalten
        });
        delay.play();
        pressAnyButton.setOnAction(actionEvent -> app.show("/authScreen"));
        pressAnyButton.setOnKeyPressed(keyEvent -> app.show("/authScreen"));
    }

    // Helfermethode zur Einblendung
    private void fadeInNode(Node node, int durationMillis) {
        node.setOpacity(0);
        node.setVisible(true);
        FadeTransition fade = new FadeTransition(Duration.millis(durationMillis), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

}
