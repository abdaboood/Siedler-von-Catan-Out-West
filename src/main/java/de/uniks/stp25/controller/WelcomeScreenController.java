package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.MediaProvider;
import jakarta.websocket.OnClose;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.util.Duration;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnDestroy;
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
    public MediaView vid;
    @FXML
    public StackPane root;
    @FXML
    public ImageView background;
    @FXML
    public HBox musicContainer;

    public PauseTransition delay;
    @Inject
    public App app;


    @SubComponent
    @Inject
    public MusicSettingComponent musicSettingComponent;
    @Inject
    public MediaProvider mediaProvider;

    @Inject
    public WelcomeScreenController() {
    }

    @OnInit
    public void getTitle() {
        app.stage().setTitle("Out West - WelcomeScreen");
    }

    @OnRender
    public void render() {
//        background.setImage(Constants.BACKGROUND_IMAGE);
//        background.fitWidthProperty().bind(root.widthProperty());
//        background.fitHeightProperty().bind(root.heightProperty());
//        background.setPreserveRatio(false);


        MediaPlayer player = Constants.getBackgroundVideo();
        if (player != null) {
            vid.setMediaPlayer(player);
            vid.fitWidthProperty().bind(root.widthProperty());
            vid.fitHeightProperty().bind(root.heightProperty());
            vid.setPreserveRatio(false);

            player.setCycleCount(MediaPlayer.INDEFINITE);
            player.play();
        }


        //add MusicSetting
        if (musicSettingComponent != null) {
            musicContainer.getChildren().add(musicSettingComponent);
        }

        pressAnyButton.setVisible(false);
        container.setVisible(false);

        delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(event -> {
            fadeInNode(container, 1000); // 1 Sekunde Einblendung
            pressAnyButton.setVisible(true); // optional, da im container enthalten
            root.setOnKeyPressed(keyEvent -> app.show("/authScreen"));

        });
        delay.play();
        pressAnyButton.setOnAction(actionEvent -> app.show("/authScreen"));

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

    @OnDestroy
    public void destroy() {
//        // 1. Stoppe die Hintergrundvideo-Wiedergabe sicher
//        MediaPlayer player = vid.getMediaPlayer();
//        if (player != null) {
//            player.stop();
//            vid.setMediaPlayer(null);
//        }

        // 2. Entferne Event-Handler
        if( pressAnyButton != null) {
            pressAnyButton.setOnAction(null);
            pressAnyButton.setVisible(false);
            pressAnyButton = null;
        }
        if (root != null){
            root.setOnKeyPressed(null);
            root = null;
        }

        // 3. Stoppe und lösche die PauseTransition
        if (delay != null) {
            delay.stop();
            delay.setOnFinished(null);
            delay = null;
        }

        // 4. UI-Status zurücksetzen (optional, aber hilfreich)
        container.setVisible(false);
        container.setOpacity(0);  // In case FadeTransition verändert hat

        // 5. Entferne Subkomponenten aus Containern
        musicContainer.getChildren().clear();

        // 6. Subkomponente selbst zerstören
        if (musicSettingComponent != null) {
            musicSettingComponent.destroy();  // Falls vorhanden!
            musicSettingComponent = null;
        }

        // 7. Hintergrundbild (falls gesetzt) entfernen (optional)
        background.setImage(null);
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
